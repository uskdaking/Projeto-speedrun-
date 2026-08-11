/* =========================================================
   Calculadora de Média — JavaScript (Vanilla JS)
   Projeto acadêmico — Oficina AI

   Etapa 001: foco em estrutura e comunicação básica com o
   backend Java. O cálculo completo da média será implementado
   em uma próxima etapa.
   ========================================================= */

// Endereço do backend Java. Ajuste aqui se mudar a porta do servidor.
const URL_BACKEND = "http://localhost:8080";

// Elementos usados na página
const btnTestar = document.getElementById("btn-testar");
const statusConexao = document.getElementById("status-conexao");
const btnCalcular = document.getElementById("btn-calcular");
const areaResultado = document.getElementById("area-resultado");

/**
 * Testa a comunicação com o backend Java chamando o endpoint /api/ping.
 * Serve para validar, na Etapa 001, que o frontend conversa com o Java.
 */
async function testarConexao() {
    statusConexao.className = "status status-neutro";
    statusConexao.textContent = "Testando conexão com o backend…";

    try {
        const resposta = await fetch(URL_BACKEND + "/api/ping");
        if (!resposta.ok) {
            throw new Error("Resposta inesperada do servidor");
        }
        const dados = await resposta.json();
        statusConexao.className = "status status-sucesso";
        statusConexao.textContent = "Conectado! " + dados.mensagem;
    } catch (erro) {
        statusConexao.className = "status status-erro";
        statusConexao.textContent =
            "Não foi possível conectar ao backend. " +
            "Verifique se o servidor Java está em execução.";
    }
}

/**
 * Placeholder do cálculo. Na Etapa 001 apenas informamos que a
 * funcionalidade completa chega na próxima etapa.
 */
function calcularMedia() {
    areaResultado.className = "area-resultado sucesso";
    areaResultado.textContent =
        "A interface está pronta. O cálculo da média pelo backend Java " +
        "será implementado na próxima etapa do projeto.";
}

btnTestar.addEventListener("click", testarConexao);
btnCalcular.addEventListener("click", calcularMedia);
