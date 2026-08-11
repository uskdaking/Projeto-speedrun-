# Calculadora de Média — Oficina AI

Aplicação web acadêmica para calcular a **média aritmética simples** das
avaliações de um aluno. As notas vão de **0 a 10** e todas têm o **mesmo peso**.

> Exemplo: notas 7, 8 e 9 → `(7 + 8 + 9) / 3 = 8`

Este repositório está na **Etapa 001 (estrutura inicial)**. A interface e a
comunicação básica entre frontend e backend já existem; o cálculo completo da
média será implementado em uma próxima etapa.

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
│   └── script.js    interação e chamada ao backend
├── backend/
│   └── MediaServer.java   servidor Java + regra de cálculo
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
[`backend/MediaServer.java`](backend/MediaServer.java), deixado pronto para ser
conectado a um endpoint na próxima etapa.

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

Nesta etapa, o frontend chama `GET /api/ping` para provar que a comunicação
funciona. Nas próximas etapas, as notas serão enviadas ao backend, que
calculará a média e devolverá o resultado.

## Situação atual (Etapa 001)

- [x] Estrutura de pastas
- [x] HTML, CSS e JavaScript iniciais
- [x] Backend Java mínimo respondendo a `/api/ping`
- [x] Teste de conexão frontend ↔ backend
- [ ] Cálculo da média enviado ao backend *(próxima etapa)*
