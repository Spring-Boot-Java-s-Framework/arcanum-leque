# CLAUDE.md

Guia para assistentes de IA (e para quem chega no projeto) trabalharem no
arcanum-leque, a API do Leque de Vagas. Vale o que está aqui; o detalhe está no
[README](README.md) e no [CONTRIBUTING](.github/CONTRIBUTING.md).

## Projeto

- API REST em **Java 21 + Spring Boot 4.1**, Maven (wrapper `./mvnw`), projeto
  na raiz do repositório.
- Curso: Introdução ao Spring Boot. Contrato de avaliação: o professor clona a
  `main`, cria `.env` a partir de `.env.example`, roda `./mvnw spring-boot:run`
  e executa o `requisicoes.http` de cima para baixo.
- Banco: PostgreSQL no Supabase; credenciais só no `.env` (lido pelo
  `spring.config.import`). Nunca ler, imprimir nem commitar o `.env`.

## Comandos

| Ação | Comando |
| ---- | ------- |
| Rodar | `./mvnw spring-boot:run` |
| Testes | `./mvnw verify` |
| Testes sem JDK local | `docker build -f docker/Dockerfile --target test -t arcanum-leque:test . && docker run --rm arcanum-leque:test` |
| Subir com Docker | `docker compose -f docker/docker-compose.yml up web` |

## Código

- Pacote base `br.com.arcanumleque`; uma pasta por frente (`vaga`, `empresa`,
  `pessoa`, `estatisticas`) com `controlador/ servico/ repositorio/ modelo/
  dto/ excecao/`, mais `comum/`.
- Tudo em português (pacotes, métodos, variáveis, mensagens, Javadoc). Classes
  mantêm o sufixo do Spring: `VagaController`, `VagaService`, `VagaRepository`.
- Regras duras:
  - controller sem regra de negócio, só delega;
  - injeção por construtor com campo `final`, sem `@Autowired` em campo e sem
    `new` entre beans;
  - entidade nunca sai pela API: DTOs `XEntrada` / `XResposta` com
    `XResposta.de(...)` (respostas agregadas, como `EstatisticasResposta`, não
    convertem uma entidade e não têm `de`);
  - erros em Problem Details; exceções da frente estendem as bases de
    `comum.excecao` (404, 409, 422); nenhuma rota responde 500;
  - verbos públicos de controllers e services das frentes de cadastro (vaga,
    pessoa, empresa): `listar`, `buscarPorId`, `criar`, `atualizar(id, entrada)`,
    `remover`.
- Documentação só em Javadoc acima de classes e métodos. Toda classe tem
  `@author` (nome real de quem criou) e `@since` (AAAA-MM-DD). Sem comentários
  `//` ou `/* */` no meio do código. Nos testes, `@DisplayName` explica o caso.
- DRY no conhecimento (uma regra num lugar só); YAGNI (nada de abstração para
  um caso só, nada de código sem uso).

## Frentes e donos

| Frente | Pacote | Dono |
| ------ | ------ | ---- |
| Vaga | `vaga` | Carlos Neto (@CarlosNeto-dev) |
| Empresa | `empresa` | Ian (@IanFontanive) |
| Pessoa e candidatura | `pessoa` | Rosane Neckel (@rosaneneckel) |
| Busca e estatísticas | `estatisticas` | Pedro Brunet (@pedrobrunet) |

Cada pessoa commita na própria frente; mexer na frente de outra pessoa só com
combinação prévia e revisão dela.

## Git

- GitFlow: **uma branch por issue**, com o nome dela
  (`feature|fix|refactor|chore|docs/<N>-slug`), a partir da `develop`;
  `release/vX.Y.Z` para a `main`; `extra/testes-ci` (a criar antes da
  primeira release) guarda testes MockMvc e workflows e nunca entra na `main`.
- Merge: **squash** de qualquer branch de issue na `develop`; **merge commit**
  de `release`/`hotfix` na `main`, com tag, `gh release create` e back-merge
  `main → develop` no mesmo comando aprovado. A `main` não tem GitHub Actions
  (o enunciado proíbe).
- Conventional Commits em português: `tipo(frente): resumo`.
- **Sem** trailer `Co-Authored-By` nem "Generated with" em commits, PRs ou
  issues.
- Nunca fazer commit, push, merge ou rebase sem pedido explícito.
- Commits e pushs do Carlos Neto são feitos pelo agente de GitHub, só depois
  da aprovação dele, num **único comando** encadeado (issue, branch, commit e
  push juntos), mostrado por inteiro antes de rodar.

## Documentação

- Só em português; sem espelhos em inglês.
- Rota nova ou mudada: atualizar `requisicoes.http` e, se mudar o contrato, a
  tabela "Mudanças de contrato" do README.
