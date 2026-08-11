/* =========================================================
   Configuração do frontend — Oficina AI

   Este é o ÚNICO lugar para ajustar o endereço do backend.
   - Em desenvolvimento (abrindo em localhost), usa o Java local.
   - Em produção (site publicado na Netlify), usa a URL do backend
     hospedado que você deve preencher em BACKEND_PRODUCAO.
   ========================================================= */

// TODO (deploy): depois de hospedar o backend Java, coloque a URL HTTPS aqui.
// Exemplo: "https://projeto-media-backend.onrender.com"
const BACKEND_PRODUCAO = "https://SUBSTITUA-PELA-URL-DO-BACKEND";

// Detecta automaticamente se está rodando localmente.
const rodandoLocalmente =
    location.hostname === "localhost" ||
    location.hostname === "127.0.0.1" ||
    location.hostname === ""; // arquivo aberto direto (file://)

const URL_BACKEND = rodandoLocalmente
    ? "http://localhost:8080"
    : BACKEND_PRODUCAO;
