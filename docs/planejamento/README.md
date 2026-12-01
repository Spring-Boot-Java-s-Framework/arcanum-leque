# 🧭 docs/planejamento

<!-- badges -->
![versão](https://img.shields.io/badge/vers%C3%A3o-0.1.0--SNAPSHOT-blue)
![status](https://img.shields.io/badge/status-planejamento-orange)
![escopo](https://img.shields.io/badge/escopo-discovery_%2B_decis%C3%B5es-blueviolet)
![licença](https://img.shields.io/badge/licen%C3%A7a-MIT-green)
[![PT-BR](https://img.shields.io/badge/lang-PT--BR-yellow)](README.md)


Discovery e decisões do time **antes de codar** — o entendimento do produto, as
perguntas levantadas e o que foi combinado.

---

## 🧭 planejamento/ vs referencias/

```mermaid
flowchart LR
    P["planejamento/ · contexto, personas, decisões · evolui"] -->|informa| R["referencias/ · teoria e enunciado · estável"]
```

| | `planejamento/` | `referencias/` |
| --- | --- | --- |
| **O que é** | entendimento e acordos do time | teoria + enunciado |
| **Muda quando** | a cada conversa/decisão | quase nunca |
| **Autoridade** | decisões do time vencem suposições | fonte da verdade da arquitetura |

---

## 📄 Documentos

| Arquivo | Assunto |
| ------- | ------- |
| [`contexto-e-publico-alvo.md`](contexto-e-publico-alvo.md) | Tema do projeto, relação das frentes com o tema, ausência de enredo de negócio, público-alvo, faixa etária, leigo vs. técnico, personas, regras duras e **decisões do time** |

---

## ✅ Registro de decisões

| # | Decisão | Motivo | Impacto |
| - | ------- | ------ | ------- |
| D1 ~~substituída por D8~~ | **Persistência = lista em memória** (sem banco) | ~12 vagas, 5 empresas, 6 pessoas, dados fixos — banco real seria over-engineering | `docker/` e `.devcontainer/` não sobem SGBD; só o repository conhece a origem dos dados |
| D2 | **`/estatisticas` agrega só vagas** | segue o enunciado; evita acoplar a frente 4 às outras três | `EstatisticasService` injeta apenas `VagaRepository` |
| D3 | **Vaga ↔ Empresa é vínculo de domínio, não de código** | `empresaSlug` é `String` (por valor) → frentes 1 e 2 andam em paralelo | nenhum `import` entre as frentes; validação de slug fica para aula futura |
| D4 | **Build = Maven** (wrapper `./mvnw`) | ferramenta única, padrão do Spring Initializr; evita manter dois caminhos de build | `docker/` e `.devcontainer/` usam só Maven; sem Gradle no projeto |
| D5 ~~substituída por D9~~ | **Projeto Java em `academic/src/`**, pacote base `br.edu.faculdade`, pacotes de frente em **inglês** (`job`/`company`/`person`/`statistics`) | estrutura montada pelo dono do repo; só o **pacote** é inglês — classes e campos seguem o PT do enunciado (`VagaRepository`, `todas()`, …) | `.dockerignore` (raiz, único) deixa só `academic/src/` no contexto; layout Maven não-padrão (`pom.xml` + `main/`) via `<sourceDirectory>` |
| D6 ~~substituída por D10~~ | **Build "leve" = profile `light`** (`./mvnw -Plight`) + **jlink** no stage de produção | pedido: "transformar tudo num arquivo Java mais leve" | AOT + classes sem símbolos de debug + sem DevTools; imagem de produção com JRE sob medida |
| D7 ~~substituída por D11~~ | **Fluxo = fork + PR, GitFlow enxuto** (`main` · `develop` · `feat/<frente>`) | squad pequena, dono único de merge; `main` sempre avaliável | contribuidores dão fork, PR para `develop`; `develop → main` via PR do Carlos |
| D8 | **Persistência = JPA no PostgreSQL (Supabase)**, frente a frente | o enunciado exige banco a partir da aula 05; Pessoa já migrou, Vaga e Estatísticas migram nas próprias issues | credenciais no `.env` (lido pelo `spring.config.import`); `ddl-auto: update` |
| D9 | **Projeto Maven na raiz do repo**, pacote base `br.com.arcanumleque`, frentes em **português** com subpacotes `controlador/servico/repositorio/modelo/dto/excecao` + `comum/` | o professor roda `./mvnw spring-boot:run` direto no clone; layout Maven padrão; nome de pacote igual ao do repositório (sem domínio registrado, o nome só precisa ser único) | Docker, compose e `.dockerignore` copiam `pom.xml` + `src/` da raiz |
| D10 | **Sem profile `light` / AOT** | o AOT era gerado e nunca ligado no runtime (YAGNI); o profile repetia a configuração do plugin (DRY) | imagem de produção segue com jar em camadas + jlink |
| D11 | **GitFlow com uma branch por issue** (`feature\|fix\|refactor\|chore\|docs/<N>-slug`, `release/vX.Y.Z`, `hotfix`); **squash** na `develop`, **merge commit** na `main`; release por comando único aprovado (tag + `gh release create`); `extra/testes-ci` para testes MockMvc e workflows, nunca na `main` | o enunciado proíbe testes além do Initializr e GitHub Actions na `main`; squash deixa a `develop` com um commit por issue, com o autor do PR | detalhe em [`../../.github/CONTRIBUTING.md`](../../.github/CONTRIBUTING.md) |
| D12 | **Spring Boot 4.1** (4.1.3) | exigido pelo enunciado | `spring-boot-starter-webmvc` no lugar de `-web`; `PropertyReferenceException` mudou para `org.springframework.data.core`; 422 = `HttpStatus.UNPROCESSABLE_CONTENT`; imagem de produção: jar extraído com `-Djarmode=tools` e módulo `java.compiler` no `jlink` (o Spring Data JPA 4 usa) |

---

## 🗺️ Ver também

- [`../README.md`](../README.md) · [`../../README.md`](../../README.md)
- [`../referencias/README.md`](../referencias/README.md) — teoria e enunciado
- [`CLAUDE.md`](../../CLAUDE.md)
