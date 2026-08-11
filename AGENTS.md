# AGENTS.md — Regras permanentes do projeto

Estas regras valem para qualquer assistente de IA ou desenvolvedor que trabalhe
neste repositório. Devem ser respeitadas em todas as etapas.

## Natureza do projeto

- Projeto **acadêmico** (Oficina AI), voltado para apresentação de faculdade.
- Prioridade máxima: **simplicidade, funcionamento e clareza** — o código deve
  ser fácil de entender e explicar.

## Estrutura

- Todo o código deve permanecer dentro da pasta **`PROJETOMEDIA`**.
- Antes de criar ou apagar arquivos, analisar o que já existe.

## Tecnologias

- **Frontend:** apenas HTML5, CSS3 e JavaScript puro (Vanilla JS).
  - Proibido: React, Vue, Angular, Svelte, Vite, Next.js, Tailwind, Bootstrap,
    Material UI e qualquer biblioteca de componentes ou framework CSS.
  - Todo o visual deve ser feito com CSS próprio.
- **Backend:** Java, o mais simples possível, usando recursos nativos.
  - Proibido: Spring Boot e outros frameworks de backend (salvo autorização
    explícita por necessidade acadêmica clara).
- **Sem frameworks desnecessários** e **sem dependências pesadas**.
  - Preferir sempre a solução simples em vez de bibliotecas com muitas dependências.

## Escopo (o que NÃO fazer sem solicitação)

- Sem banco de dados (MySQL, PostgreSQL, MongoDB, Firebase, etc.).
- Sem login ou autenticação.
- Sem funcionalidades além do cálculo da média simples: nada de média ponderada,
  recuperação, aprovação/reprovação, frequência, ranking ou boletim.
- Sem landing page, dashboard, gráficos, animações excessivas ou páginas extras.
- Não implementar funcionalidades não solicitadas.

## Comunicação frontend ↔ backend

- Apenas uma **API HTTP simples** (`fetch` no JS, servidor HTTP nativo no Java).
- Proibido: GraphQL, WebSocket ou sistemas complexos de comunicação.

## Regra de negócio

- `média = soma das notas / quantidade de notas` (todas com o mesmo peso).
- Notas entre **0 e 10**; aceitar decimais (`7.5`) e vírgula (`7,5`).
- A lógica de cálculo fica centralizada no backend Java, em um método
  claramente identificável (`calcularMedia`).

## Git

- Usar duas branches: **`working`** (desenvolvimento) e **`main`** (estável / deploy).
- **Nunca fazer commit automaticamente.** Sempre perguntar: "Posso fazer o commit?"
- **Nunca fazer push** sem autorização.
- **Nunca fazer deploy** sem autorização.

## Deploy

- O frontend poderá ser publicado na Netlify.
- O backend Java deve ser hospedado separadamente (a Netlify não roda um
  servidor Java tradicional). Não improvisar soluções para forçar Java na Netlify.
- Por enquanto, priorizar o funcionamento local.

## Regra do "ask"

- Se a mensagem começar com **`ask`**, é apenas uma pergunta:
  não alterar arquivos, não executar mudanças, não commitar, não fazer push,
  não fazer deploy. Apenas responder.

## Desenvolvimento incremental

- Desenvolver por etapas. Não construir tudo de uma vez.
- Implementar uma nova funcionalidade somente quando for solicitada.
- Ao concluir uma etapa, parar e informar: arquivos criados, versões usadas,
  como executar, resultado dos testes e problemas encontrados.
