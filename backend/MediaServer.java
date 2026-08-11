import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Servidor HTTP mínimo do projeto — Oficina AI (Etapa 001).
 *
 * Usa apenas recursos nativos do Java (com.sun.net.httpserver),
 * sem nenhum framework externo. O objetivo desta etapa é apenas
 * responder a uma requisição simples para provar que o frontend
 * consegue conversar com o backend Java.
 *
 * O cálculo real da média será adicionado em uma próxima etapa,
 * no método {@link #calcularMedia(double[])} deixado abaixo.
 *
 * Como executar (é necessário o JDK, que traz o compilador javac):
 *   javac MediaServer.java
 *   java MediaServer
 *
 * O servidor sobe em: http://localhost:8080
 */
public class MediaServer {

    private static final int PORTA = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress(PORTA), 0);

        // Endpoint simples para testar a comunicação frontend -> backend.
        servidor.createContext("/api/ping", new PingHandler());

        servidor.setExecutor(null); // executor padrão
        servidor.start();
        System.out.println("Servidor Java iniciado em http://localhost:" + PORTA);
        System.out.println("Teste em: http://localhost:" + PORTA + "/api/ping");
    }

    /**
     * Responde a uma requisição simples com um JSON de confirmação.
     */
    static class PingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange troca) throws IOException {
            adicionarCors(troca);

            // Trata o "preflight" enviado pelo navegador antes de requisições cross-origin.
            if ("OPTIONS".equalsIgnoreCase(troca.getRequestMethod())) {
                troca.sendResponseHeaders(204, -1);
                troca.close();
                return;
            }

            String json = "{\"status\":\"ok\","
                    + "\"mensagem\":\"Backend Java esta funcionando.\"}";
            enviarJson(troca, 200, json);
        }
    }

    /**
     * Regra de negócio central do projeto: a média aritmética simples.
     * Todas as notas possuem o mesmo peso.
     *
     * Ainda não está ligada a nenhum endpoint nesta etapa — será
     * conectada em uma próxima etapa do projeto.
     *
     * @param notas notas das avaliações (esperadas entre 0 e 10)
     * @return a média aritmética das notas
     */
    static double calcularMedia(double[] notas) {
        double soma = 0;
        for (double nota : notas) {
            soma += nota;
        }
        return soma / notas.length;
    }

    /** Libera o acesso do frontend (CORS) para facilitar os testes locais. */
    private static void adicionarCors(HttpExchange troca) {
        troca.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        troca.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        troca.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    /** Envia uma resposta JSON com o código de status informado. */
    private static void enviarJson(HttpExchange troca, int codigo, String json) throws IOException {
        byte[] corpo = json.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(codigo, corpo.length);
        try (OutputStream saida = troca.getResponseBody()) {
            saida.write(corpo);
        }
    }
}
