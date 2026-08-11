import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Servidor HTTP do projeto — Oficina AI.
 *
 * Usa apenas recursos nativos do Java (com.sun.net.httpserver),
 * sem nenhum framework externo.
 *
 * Endpoints:
 *   GET  /api/ping   -> confirma que o backend esta no ar
 *   POST /api/media  -> recebe as notas e devolve a media
 *
 * A regra de negocio central (a media) fica no metodo
 * {@link #calcularMedia(double[])}.
 *
 * Como executar (e necessario o JDK, que traz o compilador javac):
 *   javac MediaServer.java
 *   java MediaServer
 *
 * O servidor sobe em: http://localhost:8080
 */
public class MediaServer {

    public static void main(String[] args) throws IOException {
        int porta = lerPorta();
        HttpServer servidor = HttpServer.create(new InetSocketAddress(porta), 0);

        // Endpoint simples para testar a comunicacao frontend -> backend.
        servidor.createContext("/api/ping", new PingHandler());

        // Endpoint que recebe as notas e devolve a media calculada.
        servidor.createContext("/api/media", new MediaHandler());

        servidor.setExecutor(null); // executor padrao
        servidor.start();
        System.out.println("Servidor Java iniciado na porta " + porta);
        System.out.println("Local: http://localhost:" + porta + "/api/ping");
    }

    /**
     * Le a porta da variavel de ambiente PORT (usada por hosts na nuvem,
     * como Render/Railway). Se nao existir, usa 8080 para desenvolvimento local.
     */
    private static int lerPorta() {
        String porta = System.getenv("PORT");
        if (porta != null && !porta.trim().isEmpty()) {
            try {
                return Integer.parseInt(porta.trim());
            } catch (NumberFormatException e) {
                // valor invalido: cai para a porta padrao
            }
        }
        return 8080;
    }

    /**
     * Regra de negocio central do projeto: a media aritmetica simples.
     * Todas as notas possuem o mesmo peso.
     *
     * @param notas notas das avaliacoes (esperadas entre 0 e 10)
     * @return a media aritmetica das notas
     */
    static double calcularMedia(double[] notas) {
        double soma = 0;
        for (double nota : notas) {
            soma += nota;
        }
        return soma / notas.length;
    }

    /**
     * Responde a uma requisicao simples com um JSON de confirmacao.
     */
    static class PingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange troca) throws IOException {
            adicionarCors(troca);
            if (tratarPreflight(troca)) {
                return;
            }
            String json = "{\"status\":\"ok\","
                    + "\"mensagem\":\"Backend Java esta funcionando.\"}";
            enviarJson(troca, 200, json);
        }
    }

    /**
     * Recebe as notas (JSON: {"notas":[7,8,9]}), valida, calcula a media
     * e devolve o resultado. A validacao tambem acontece aqui, no backend,
     * para que a regra fique centralizada no Java.
     */
    static class MediaHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange troca) throws IOException {
            adicionarCors(troca);
            if (tratarPreflight(troca)) {
                return;
            }

            if (!"POST".equalsIgnoreCase(troca.getRequestMethod())) {
                enviarJson(troca, 405, "{\"erro\":\"Use o metodo POST para calcular a media.\"}");
                return;
            }

            String corpo = lerCorpo(troca);

            double[] notas;
            try {
                notas = extrairNotas(corpo);
            } catch (NumberFormatException e) {
                enviarJson(troca, 400,
                        "{\"erro\":\"Uma das notas nao e um numero valido.\"}");
                return;
            }

            // Validacoes da regra de negocio.
            if (notas.length == 0) {
                enviarJson(troca, 400,
                        "{\"erro\":\"Informe pelo menos uma nota valida.\"}");
                return;
            }
            for (double nota : notas) {
                if (nota < 0 || nota > 10) {
                    enviarJson(troca, 400,
                            "{\"erro\":\"As notas devem estar entre 0 e 10.\"}");
                    return;
                }
            }

            double media = calcularMedia(notas);
            String json = "{\"media\":" + media + ",\"quantidade\":" + notas.length + "}";
            enviarJson(troca, 200, json);
        }
    }

    /**
     * Extrai as notas de um corpo JSON no formato {"notas":[7,8,9]}.
     * Faz uma leitura simples (sem biblioteca externa): pega o trecho
     * entre colchetes e converte cada valor para numero.
     */
    private static double[] extrairNotas(String corpo) {
        int inicio = corpo.indexOf('[');
        int fim = corpo.indexOf(']');
        if (inicio < 0 || fim < 0 || fim <= inicio + 1) {
            return new double[0];
        }
        String miolo = corpo.substring(inicio + 1, fim).trim();
        if (miolo.isEmpty()) {
            return new double[0];
        }
        String[] partes = miolo.split(",");
        List<Double> lista = new ArrayList<>();
        for (String parte : partes) {
            String valor = parte.trim();
            if (!valor.isEmpty()) {
                lista.add(Double.parseDouble(valor));
            }
        }
        double[] notas = new double[lista.size()];
        for (int i = 0; i < notas.length; i++) {
            notas[i] = lista.get(i);
        }
        return notas;
    }

    /** Le todo o corpo da requisicao como texto (compativel com Java 8+). */
    private static String lerCorpo(HttpExchange troca) throws IOException {
        try (InputStream entrada = troca.getRequestBody();
             ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] pedaco = new byte[1024];
            int lidos;
            while ((lidos = entrada.read(pedaco)) != -1) {
                buffer.write(pedaco, 0, lidos);
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /**
     * Trata o "preflight" (OPTIONS) que o navegador envia antes de
     * requisicoes cross-origin. Retorna true se ja respondeu.
     */
    private static boolean tratarPreflight(HttpExchange troca) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(troca.getRequestMethod())) {
            troca.sendResponseHeaders(204, -1);
            troca.close();
            return true;
        }
        return false;
    }

    /** Libera o acesso do frontend (CORS) para facilitar os testes locais. */
    private static void adicionarCors(HttpExchange troca) {
        troca.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        troca.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        troca.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    /** Envia uma resposta JSON com o codigo de status informado. */
    private static void enviarJson(HttpExchange troca, int codigo, String json) throws IOException {
        byte[] corpo = json.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(codigo, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }
}
