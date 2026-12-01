# 🐳 docker

Imagem e serviços para rodar a API sem instalar Java. O contexto de build é a
**raiz do repositório** (`pom.xml` + `src/`); o `.dockerignore` da raiz deixa
entrar só o projeto Maven.

## Serviços

| Serviço | Para quê | Porta do host |
| ------- | -------- | ------------- |
| `web` | desenvolvimento: hot reload + debug remoto (JDWP) | 8080 (API), 5005 (debug) |
| `app` | execução normal, sem debug | 8081 |
| `test` | roda `./mvnw verify` e sai | 8082 |
| `prod` | imagem mínima (JRE via jlink), com healthcheck | 8090 |

## Como usar

1. Na raiz: copie `.env.example` para `.env` (credenciais do banco). Os
   serviços `web`, `app` e `prod` recebem o `.env` pelo `env_file`.
2. Opcional: copie `docker/.env.example` para `docker/.env` para trocar as
   portas do host.
3. Suba:

   ```bash
   docker compose -f docker/docker-compose.yml up web     # desenvolvimento
   docker compose -f docker/docker-compose.yml run --rm test   # testes
   docker compose -f docker/docker-compose.yml up -d prod      # produção
   ```

## Stages do Dockerfile

`base` (dependências em cache) → `debug` / `test` → `builder` (jar em camadas
+ `jlink`) → `production` (Debian slim, usuário não-root, healthcheck em
`/actuator/health`). O healthcheck fica só no Dockerfile; o compose não repete.
