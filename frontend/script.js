/* =========================================================
   Calculadora de Média — JavaScript (Vanilla JS)
   Projeto acadêmico — Oficina AI

   Responsável por: capturar as notas, validar, enviar ao
   backend Java, receber a média e atualizar a tela.
   ========================================================= */

// Endereço do backend Java. Ajuste aqui se mudar a porta do servidor.
const URL_BACKEND = "http://localhost:8080";

// Elementos usados na página
const btnTestar = document.getElementById("btn-testar");
const statusConexao = document.getElementById("status-conexao");
const listaAvaliacoes = document.getElementById("lista-avaliacoes");
const btnAdicionar = document.getElementById("btn-adicionar");
const btnCalcular = document.getElementById("btn-calcular");
const areaResultado = document.getElementById("area-resultado");

/* ---------------------------------------------------------
   Lista dinâmica de avaliações
   --------------------------------------------------------- */

/** Cria uma linha de avaliação (rótulo + campo + botão remover). */
function criarLinhaAvaliacao() {
    const linha = document.createElement("div");
    linha.className = "avaliacao";

    const rotulo = document.createElement("label");
    rotulo.className = "rotulo";

    const campo = document.createElement("input");
    campo.type = "text";
    campo.className = "campo-nota";
    campo.setAttribute("inputmode", "decimal");
    campo.placeholder = "Ex.: 7,5";

    const btnRemover = document.createElement("button");
    btnRemover.type = "button";
    btnRemover.className = "botao-remover";
    btnRemover.textContent = "✕";
    btnRemover.setAttribute("aria-label", "Remover avaliação");
    btnRemover.addEventListener("click", function () {
        linha.remove();
        renumerarAvaliacoes();
    });

    linha.appendChild(rotulo);
    linha.appendChild(campo);
    linha.appendChild(btnRemover);
    listaAvaliacoes.appendChild(linha);
    renumerarAvaliacoes();
}

/** Atualiza os números dos rótulos ("Avaliação 1", "Avaliação 2"...). */
function renumerarAvaliacoes() {
    const linhas = listaAvaliacoes.querySelectorAll(".avaliacao");
    linhas.forEach(function (linha, indice) {
        const numero = indice + 1;
        const rotulo = linha.querySelector(".rotulo");
        const campo = linha.querySelector(".campo-nota");
        rotulo.textContent = "Avaliação " + numero;
        campo.setAttribute("aria-label", "Nota da avaliação " + numero);
        // Mantém pelo menos uma avaliação: esconde o remover quando só há uma.
        const btnRemover = linha.querySelector(".botao-remover");
        btnRemover.style.visibility = linhas.length > 1 ? "visible" : "hidden";
    });
}

/* ---------------------------------------------------------
   Cálculo da média (envia as notas ao backend Java)
   --------------------------------------------------------- */

/**
 * Lê os campos, valida e envia as notas ao backend para calcular a média.
 */
async function calcularMedia() {
    const campos = listaAvaliacoes.querySelectorAll(".campo-nota");
    const notas = [];

    for (let i = 0; i < campos.length; i++) {
        const texto = campos[i].value.trim().replace(",", "."); // aceita 7,5
        if (texto === "") {
            return mostrarErro("Preencha a nota da Avaliação " + (i + 1) + ".");
        }
        const nota = Number(texto);
        if (Number.isNaN(nota)) {
            return mostrarErro("A nota da Avaliação " + (i + 1) + " não é um número válido.");
        }
        if (nota < 0 || nota > 10) {
            return mostrarErro("A nota da Avaliação " + (i + 1) + " deve estar entre 0 e 10.");
        }
        notas.push(nota);
    }

    if (notas.length === 0) {
        return mostrarErro("Adicione pelo menos uma avaliação.");
    }

    try {
        const resposta = await fetch(URL_BACKEND + "/api/media", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ notas: notas })
        });
        const dados = await resposta.json();

        if (!resposta.ok) {
            return mostrarErro(dados.erro || "Não foi possível calcular a média.");
        }
        mostrarSucesso(dados.media, dados.quantidade);
    } catch (erro) {
        mostrarErro(
            "Não foi possível falar com o backend. " +
            "Verifique se o servidor Java está em execução."
        );
    }
}

/** Formata a média evitando casas decimais desnecessárias (8.0 -> "8", 8.333 -> "8,33"). */
function formatarMedia(valor) {
    const arredondado = Math.round(valor * 100) / 100;
    return arredondado.toLocaleString("pt-BR");
}

function mostrarSucesso(media, quantidade) {
    areaResultado.className = "area-resultado sucesso";
    areaResultado.textContent =
        "Média final: " + formatarMedia(media) +
        " (com base em " + quantidade + " avaliação(ões)).";
}

function mostrarErro(mensagem) {
    areaResultado.className = "area-resultado erro";
    areaResultado.textContent = mensagem;
}

/* ---------------------------------------------------------
   Teste de conexão com o backend
   --------------------------------------------------------- */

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

/* ---------------------------------------------------------
   Inicialização
   --------------------------------------------------------- */

btnTestar.addEventListener("click", testarConexao);
btnAdicionar.addEventListener("click", criarLinhaAvaliacao);
btnCalcular.addEventListener("click", calcularMedia);

// Começa com três avaliações, como no exemplo do projeto.
criarLinhaAvaliacao();
criarLinhaAvaliacao();
criarLinhaAvaliacao();
