# 🧰 .devcontainer

Ambiente de desenvolvimento do VS Code com Java 21 e Maven, igual para as
quatro frentes (elas são pacotes do mesmo app, não projetos separados).

## Como usar

1. Instale a extensão **Dev Containers** no VS Code.
2. `Ctrl+Shift+P` → **Dev Containers: Reopen in Container**.
3. Na raiz, copie `.env.example` para `.env` e rode:

   ```bash
   ./mvnw spring-boot:run
   ```

A API fica em `http://localhost:8080` (porta encaminhada automaticamente).

O container não tem Docker dentro. Para os serviços do compose, use o
terminal da sua máquina (veja [`../docker/README.md`](../docker/README.md)).
