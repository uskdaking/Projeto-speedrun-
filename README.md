# Calculadora de Média — Oficina AI

Aplicação web acadêmica para calcular a **média aritmética simples** das
avaliações de um aluno. As notas vão de **0 a 10** e todas têm o **mesmo peso**.

> Exemplo: notas 7, 8 e 9 → `(7 + 8 + 9) / 3 = 8`

A interface, a comunicação frontend↔backend e o **cálculo da média no backend
Java** já estão funcionando.

---

## Objetivo

Auxiliar uma escola no cálculo da média das avaliações de um aluno, de forma
simples e fácil de apresentar em uma atividade de faculdade.

## Tecnologias

- **Frontend:** HTML5, CSS3 e JavaScript puro (sem frameworks).
- **Backend:** Java puro, usando o servidor HTTP nativo
  (`com.sun.net.httpserver`), sem Spring nem outras bibliotecas.
- **Sem banco de dados** e **sem login** nesta versão.

## Estrutura do projeto

```text
ProjetoMedia/
├── frontend/
│   ├── index.html   estrutura da página
│   ├── style.css    aparência (CSS próprio, responsivo)
│   ├── config.js    URL do backend (local x produção)
│   └── script.js    interação e chamada ao backend
├── backend/
│   ├── MediaServer.java   servidor Java + regra de cálculo
│   └── Dockerfile         empacota o backend para deploy
├── netlify.toml     publica o frontend na Netlify
├── README.md
└── AGENTS.md
```

## Pré-requisitos

- **JDK (Java Development Kit) 8 ou superior** — é necessário o `javac` para
  compilar o backend.
  - Verifique com: `javac -version`
  - Se aparecer "javac não encontrado", instale um JDK (por exemplo o
    [Eclipse Temurin/Adoptium](https://adoptium.net/)). Apenas o JRE **não**
    é suficiente para compilar.
- Um navegador web para abrir o frontend.
- Node.js **não** é necessário.

## Como executar

### 1. Iniciar o backend Java

Na pasta `backend/`:

```bash
javac MediaServer.java
java MediaServer
```

O servidor sobe em `http://localhost:8080`. Para testar diretamente no
navegador, acesse `http://localhost:8080/api/ping` — deve retornar:

```json
{"status":"ok","mensagem":"Backend Java esta funcionando."}
```

#### Endpoints disponíveis

| Método | Caminho | O que faz |
|--------|---------|-----------|
| `GET`  | `/api/ping`  | Confirma que o backend está no ar. |
| `POST` | `/api/media` | Recebe as notas e devolve a média. |

Exemplo de chamada ao cálculo:

```json
// requisição (corpo)
{"notas": [7, 8, 9]}

// resposta
{"media": 8.0, "quantidade": 3}
```

Se alguma nota for inválida (fora de 0–10, vazia ou não numérica), o backend
responde com HTTP 400 e uma mensagem amigável, por exemplo:
`{"erro": "As notas devem estar entre 0 e 10."}`

### 2. Abrir o frontend

Abra o arquivo `frontend/index.html` no navegador (duplo clique já funciona).

Clique em **Testar conexão** para confirmar que o frontend conversa com o
backend Java.

## Como funciona o cálculo

A regra de negócio central é a média aritmética simples:

```text
média = soma das notas / quantidade de notas
```

Ela fica no método `calcularMedia(double[] notas)` em
[`backend/MediaServer.java`](backend/MediaServer.java), chamado pelo endpoint
`POST /api/media`.

## Como frontend e backend se comunicam

```text
Navegador (script.js)
      │  requisição HTTP (fetch)
      ▼
Servidor Java (MediaServer.java)
      │  processa e responde
      ▼
Navegador exibe o resultado
```

O frontend valida as notas (aceitando vírgula ou ponto, ex.: `7,5`), envia a
lista para `POST /api/media`, o Java calcula a média e o resultado é exibido
na tela. A validação também é refeita no backend, mantendo a regra centralizada.

## Deploy

O frontend e o backend são publicados **separadamente**, pois a Netlify hospeda
apenas sites estáticos e não executa um servidor Java.

### Onde ajustar a URL do backend

O único lugar a configurar é [`frontend/config.js`](frontend/config.js):
em `localhost` ele usa `http://localhost:8080`; no site publicado, ele usa a
variável `BACKEND_PRODUCAO`, onde você coloca a URL HTTPS do backend hospedado.

### Frontend na Netlify

1. Conecte o repositório do GitHub na Netlify.
2. A Netlify lê o [`netlify.toml`](netlify.toml), que publica a pasta `frontend`
   (site estático, sem passo de build).
3. Após publicar o backend, edite `BACKEND_PRODUCAO` em `frontend/config.js` com
   a URL do backend e faça um novo commit — a Netlify republica automaticamente.

### Backend Java em um host de contêiner

A Netlify não roda o backend. Use um serviço que execute contêineres
(por exemplo Render, Railway ou Fly.io), a partir do
[`backend/Dockerfile`](backend/Dockerfile):

1. Crie um serviço apontando para este repositório, com a raiz/contexto em
   `backend/` (onde está o `Dockerfile`).
2. O servidor lê a porta da variável de ambiente `PORT` (fornecida pelo host);
   localmente, sem `PORT`, usa 8080.
3. Confirme que o serviço expõe HTTPS — o frontend na Netlify (HTTPS) só
   consegue chamar um backend também em HTTPS.

> Observação: o backend libera CORS para qualquer origem (`*`) para facilitar os
> testes. Em produção, é possível restringir à URL do site na Netlify.

> Importante: nenhum deploy é feito automaticamente. Publique quando quiser,
> seguindo os passos acima.

## Situação atual

- [x] Estrutura de pastas
- [x] HTML, CSS e JavaScript iniciais
- [x] Backend Java respondendo a `/api/ping`
- [x] Teste de conexão frontend ↔ backend
- [x] Adicionar/remover avaliações na tela
- [x] Cálculo da média enviado ao backend Java
- [x] Validação de notas (0–10, vazias, não numéricas) com mensagens amigáveis
- [x] Preparação para deploy (Netlify + Dockerfile do backend)
