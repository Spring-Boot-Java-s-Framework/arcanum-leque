# 🗂️ arcanum-leque — API do Leque de Vagas

![versão](https://img.shields.io/badge/vers%C3%A3o-1.0.1-blue)
![Java](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![build](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white)
![licença](https://img.shields.io/badge/licen%C3%A7a-MIT-green)

API REST de um catálogo de vagas de tecnologia para quem está migrando de
carreira. Projeto em equipe do curso **Introdução ao Spring Boot**
([brief do projeto](https://aulas.umlequedetecnologia.com.br/material/introducao-spring-boot/projeto/brief.html)).
Só o servidor: não há tela.

## ▶️ Como rodar

Pré-requisito: **Java 21** (o `./mvnw` baixa o Maven sozinho).

1. Copie `.env.example` para `.env` na raiz e preencha `DB_URL`, `DB_USER` e
   `DB_PASSWORD` com os dados do Supabase. O `.env` nunca vai para o GitHub.
2. Na raiz do repositório:

   ```bash
   ./mvnw spring-boot:run
   ```

3. A API sobe em `http://localhost:8080` (sem o `.env` ela não sobe: o JPA
   conecta no banco na inicialização). Execute o
   [`requisicoes.http`](requisicoes.http) de cima para baixo: cada chamada diz o
   status esperado.

O Spring lê o `.env` sozinho (`spring.config.import` no
[`application.yml`](src/main/resources/application.yml)), sem precisar
exportar variáveis; uma variável de ambiente de verdade (ex.: `DB_URL`) vale
mais que o `.env`. Com Docker: veja [`docker/README.md`](docker/README.md).

Num banco vazio, as tabelas nascem do `ddl-auto` e os dados da carga em
[`src/main/resources/dados/`](src/main/resources/dados) (cada arquivo só
insere o que ainda falta, então pode subir quantas vezes quiser).

Os testes (`./mvnw verify`) sobem a aplicação num H2 em memória
([`src/test/resources/application.yml`](src/test/resources/application.yml)):
não precisam de `.env`, Supabase nem Docker.

## 👥 As quatro frentes

| Frente | Responsável | GitHub | Pacote | Persistência | Rotas |
| ------ | ----------- | ------ | ------ | ------------ | ----- |
| 1 · Vaga | Carlos Neto | @CarlosNeto-dev | `vaga` | JPA · PostgreSQL (vaga, tecnologia, vaga_tecnologia) | `GET /vagas?page=&size=&sort=`, `POST /vagas`, `GET/PUT/DELETE /vagas/{id}` |
| 2 · Empresa | Ian | @IanFontanive | `empresa` | a fazer | `/empresas` (a fazer) |
| 3 · Pessoa e candidatura | Rosane Neckel | @rosaneneckel | `pessoa` | JPA · PostgreSQL (pessoa, candidatura) | `GET/POST /pessoas`, `GET/PUT/DELETE /pessoas/{id}`, `GET/POST /pessoas/{id}/candidaturas`, `POST /pessoas/{id}/candidaturas/lote`, `DELETE /pessoas/{id}/candidaturas/{candidaturaId}` |
| 4 · Busca e números | Pedro Brunet | @pedrobrunet | `estatisticas` | lê as vagas | `GET /vagas/busca`, `GET /estatisticas` |

## 📜 Contrato e erros

- Entrada e saída são sempre DTOs (`XEntrada` / `XResposta`); a entidade nunca
  sai pela API.
- Erros saem em **Problem Details** (`application/problem+json`):

  | Status | Quando |
  | ------ | ------ |
  | 400 | campo ausente, parâmetro inválido, JSON malformado |
  | 404 | recurso não existe |
  | 409 | conflito (duplicado, e-mail repetido, registro com vínculos) |
  | 422 | regra de negócio violada |

  Rota inexistente (404) e método não permitido (405) mantêm o status do
  Spring, também em Problem Details. Nenhuma rota deve responder 500; se
  responder, é bug.

## 🔄 Mudanças de contrato

| Data | Frente | Antes | Depois |
| ---- | ------ | ----- | ------ |
| 2026-11-29 | Pessoa | rotas em memória | JPA no PostgreSQL; e-mail único (409) |
| 2026-11-30 | Pessoa | `/pessoa`, 404 sem corpo, `area`/`senioridade` opcionais | `/pessoas`, 404 em Problem Details, os dois campos obrigatórios |
| 2026-11-30 | Busca | `area` até 50 caracteres, comparação com acento | `area` até 60, `junior` encontra `Júnior` |
| 2026-11-30 | Estatísticas | `totalDeVagas` int, mapas sem ordem | tudo `long`, mapas em ordem alfabética |
| 2026-11-30 | Vaga | `GET /vagas` devolvia uma lista; id texto (UUID); sem descrição nem tecnologias na resposta; dados em memória | `GET /vagas` devolve uma **página** (`conteudo`, `pagina`, `tamanho`, `totalDeElementos`, `totalDePaginas`; até 20 por página; `sort` inválido = 400); id numérico; resposta com `descricao` e `tecnologias`; entrada aceita `tecnologias` (nomes do catálogo, senão 422); dados no PostgreSQL com carga em `src/main/resources/dados/` |
| 2026-12-01 | Vaga, Pessoa | senioridade em dois formatos: Vaga em texto ("Júnior", inválida = 422), Pessoa em enum (`JUNIOR`; aceitava número, como `0`) | um enum só (`comum.modelo.Senioridade`): a entrada aceita qualquer grafia (`Júnior`, `junior`, `JUNIOR`, `ESTAGIARIO`); a saída é sempre o rótulo (`Estágio`, `Júnior`, `Pleno`, `Sênior`), também na Pessoa; valor inválido ou número = 400 com `campos.senioridade` |
| 2026-12-01 | Vaga | `sort` aceitava qualquer campo (por `tecnologias`, sumiam vagas); página enorme, URL com codificação inválida e `/error` davam 500; tecnologias diferenciavam maiúsculas | `sort` só por `id`, `titulo`, `area`, `senioridade`, `local`, `aceitaIniciante`, `empresaSlug` (senão 400); página longe demais, URL com codificação inválida = 400; `/error` = 404; tecnologias ignoram caixa e acento, até 20 por vaga e 60 caracteres cada (senão 422); caractere nulo no texto = 422 |
| 2026-12-01 | Pessoa | e-mail diferenciava maiúsculas; `DELETE /pessoas/{id}` com vínculos = 409; sem carga inicial | e-mail sem espaços e em minúsculas (`Ana@X.com` repete `ana@x.com`, 409); candidaturas em `/pessoas/{id}/candidaturas` (vaga inexistente = 400, repetida = 409) e lote de 1 a 10 vagas, tudo ou nada; `DELETE /pessoas/{id}` apaga as candidaturas (204); carga com 6 pessoas e 4 candidaturas |
| 2026-12-01 | Pessoa | o `Location` do `POST /pessoas/{id}/candidaturas` levava a um 405 (só havia `DELETE`); a carga das pessoas gastava ids da sequência a cada reinício | `GET /pessoas/{id}/candidaturas/{candidaturaId}` (200, ou 404 se não existir ou for de outra pessoa); a carga só insere com a tabela vazia, então o primeiro `POST /pessoas` num banco novo é sempre a `/pessoas/7` |

## 🏗️ Arquitetura

Organização por frente (package-by-feature) no pacote base
`br.com.arcanumleque`. Cada frente tem as mesmas camadas:

```
src/main/java/br/com/arcanumleque/
├── Application.java
├── comum/         controlador/TratadorDeErros · excecao/ (bases 404, 409, 422) · texto/
├── vaga/          controlador/ servico/ repositorio/ modelo/ dto/ excecao/
├── empresa/       (mesma forma, a fazer)
├── pessoa/        controlador/ servico/ repositorio/ modelo/ dto/ excecao/
└── estatisticas/  controlador/ servico/ dto/
```

- `controlador` só recebe HTTP e delega; regras ficam no `servico`.
- Injeção por construtor com campo `final`; nenhum `new` entre beans.
- Mesmos verbos nos controllers e services das frentes de cadastro (Vaga,
  Pessoa, Empresa): `listar`, `buscarPorId`, `criar`,
  `atualizar(id, entrada)`, `remover`.
- Cada exceção de frente estende uma base de `comum.excecao`, então o
  `TratadorDeErros` não conhece nenhuma frente.

## 🧭 Decisões do time

O registro completo (com as decisões substituídas) está em
[`docs/planejamento/README.md`](docs/planejamento/README.md). As atuais:

- Build com **Maven** (wrapper `./mvnw`), projeto na raiz.
- Persistência **JPA no PostgreSQL (Supabase)**, migrando frente a frente.
- `/estatisticas` lê só as vagas.
- Vaga aponta para a empresa por `empresaSlug` até a FK existir.
- Documentação só em português; Javadoc só em classes e métodos, com
  `@author` e `@since`.

## 📁 Estrutura do repositório

```
.
├── pom.xml · mvnw · .mvn/     projeto Maven
├── src/                       código e recursos
├── requisicoes.http           todas as rotas com o status esperado
├── .env.example               modelo das credenciais do banco
├── docker/                    Dockerfile, compose e README
├── .devcontainer/             ambiente do VS Code
├── docs/                      planejamento e referências de estudo
└── .github/                   CONTRIBUTING, templates e CODEOWNERS
```

## 🤝 Como contribuir

GitFlow com o número da issue no nome da branch. Passo a passo em
[`.github/CONTRIBUTING.md`](.github/CONTRIBUTING.md).

## 📄 Licença

[MIT](LICENSE).
