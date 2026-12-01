# 🤝 Como contribuir

Guia do fluxo de trabalho do time. O que vale para o código está no
[README](../README.md) e no [registro de decisões](../docs/planejamento/README.md).

## 1. Branches (GitFlow)

| Branch | Sai de | Volta para | Para quê |
| ------ | ------ | ---------- | -------- |
| `main` | — | — | **entrega**: é o que o professor clona e corrige |
| `develop` | `main` | — | integração do time |
| `feature/<N>-<slug>` | `develop` | `develop` | funcionalidade nova |
| `fix/<N>-<slug>` | `develop` | `develop` | correção de bug |
| `refactor/<N>-<slug>` | `develop` | `develop` | mudança de estrutura sem mudar comportamento |
| `chore/<N>-<slug>` | `develop` | `develop` | manutenção, dependências, configuração |
| `docs/<N>-<slug>` | `develop` | `develop` | só documentação |
| `release/vX.Y.Z` | `develop` | `main` (+ back-merge em `develop`) | preparar uma entrega |
| `hotfix/vX.Y.Z` | `main` | `main` e `develop` | correção urgente de uma entrega |
| `extra/testes-ci` | `develop` | **nunca** | testes MockMvc e GitHub Actions (o enunciado proíbe na `main`); criada antes da primeira release, quando os testes saem da `develop` |

`<N>` é o número da issue; `<slug>` em minúsculas, sem acento, com hífens.
Exemplo: `feature/14-vaga-jpa`.

Ninguém trabalha direto na `main` nem na `develop`. Sem fork: todos são
colaboradores do repositório da organização.

## 2. Passo a passo

```bash
git switch develop
git pull
git switch -c feature/<N>-<slug>
# ... trabalho, commits ...
git push -u origin feature/<N>-<slug>
```

Abra o PR **para a `develop`** com `Refs #<N>` no corpo. Só o PR de release
para a `main` usa `Closes #<N>`, porque o GitHub só fecha issues quando o PR
entra na branch padrão.

## 3. Commits

[Conventional Commits](https://www.conventionalcommits.org/pt-br/v1.0.0/) em
português, no imperativo: `tipo(frente): resumo`.

Tipos: `feat`, `fix`, `refactor`, `chore`, `docs`, `build`, `test`.
Frentes: `vaga`, `empresa`, `pessoa`, `estatisticas`, `repo`.

```
feat(vaga): transformar Vaga em entidade JPA
fix(pessoa): responder 409 para e-mail repetido
```

Cada pessoa commita **na própria frente, com o próprio usuário**: o histórico
é avaliado. Sem trailers de coautoria automática.

## 4. Merge

| PR | Tipo de merge |
| -- | ------------- |
| qualquer branch de issue → `develop` | **squash** (o PR vira um commit na `develop`, com o autor do PR; os commits pequenos ficam na página do PR) |
| `release`, `hotfix` → `main` | **merge commit**, depois tag `vX.Y.Z`, release no GitHub e back-merge `main → develop` |

Cada pessoa abre o PR **da própria frente**: no squash, o commit da `develop`
fica com o autor do PR, e o histórico conta na nota. O **revisor de todos os
PRs é o Carlos Neto** (o CODEOWNERS pede a revisão dele automaticamente).

Branches empilhadas (uma issue depende da anterior) entram **em ordem**; depois
de cada squash, a próxima é rebaseada na `develop`:

```bash
git rebase --onto origin/develop <branch-anterior> <proxima-branch>
```

## 5. Release

A `main` não tem GitHub Actions (o enunciado proíbe). A entrega é feita por um
**único comando aprovado**, que:

1. confere `./mvnw verify` verde na `release/vX.Y.Z`;
2. faz o merge commit `release/vX.Y.Z → main`;
3. cria a tag `vX.Y.Z` e o release com `gh release create vX.Y.Z --generate-notes`;
4. faz o back-merge `main → develop`.

Os workflows automáticos (testes a cada push, release automático) ficam na
branch `extra/testes-ci` e só entram na `main` depois da avaliação.

## 6. Antes de abrir o PR

- [ ] `./mvnw verify` verde (sem JDK local: `docker compose -f docker/docker-compose.yml run --rm test`)
- [ ] Nenhuma rota nova responde 500
- [ ] Rotas novas no [`requisicoes.http`](../requisicoes.http) com o status esperado
- [ ] Mudou o contrato? Linha nova em "Mudanças de contrato" no README

## 7. Estilo de código

- Pacotes e código em português; classes mantêm o sufixo do Spring
  (`VagaController`, `VagaService`, `VagaRepository`).
- Cada frente: `controlador/ servico/ repositorio/ modelo/ dto/ excecao/`.
- DTOs `XEntrada` / `XResposta`, com conversão em `XResposta.de(...)`
  (respostas agregadas, como `EstatisticasResposta`, não têm `de`).
- Exceções da frente estendem `RecursoNaoEncontradoException` (404),
  `ConflitoException` (409) ou `RegraDeNegocioException` (422) de `comum`.
- Verbos públicos iguais nos controllers e services das frentes de cadastro
  (vaga, pessoa, empresa): `listar`, `buscarPorId`, `criar`,
  `atualizar(id, entrada)`, `remover`.
- Documentação só em Javadoc, acima de classes e métodos; toda classe tem
  `@author` (nome real) e `@since` (AAAA-MM-DD). Nada de comentário no meio do
  código. Nos testes, o `@DisplayName` explica cada caso.
