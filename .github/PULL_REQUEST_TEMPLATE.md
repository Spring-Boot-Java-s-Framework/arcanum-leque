## O que muda

<!-- Uma ou duas frases: o quê e por quê. -->

Refs #

## Frente

- [ ] Vaga
- [ ] Empresa
- [ ] Pessoa
- [ ] Estatísticas
- [ ] Repositório (todas)

## Como testar

<!-- Quais chamadas do requisicoes.http rodar e o que esperar. -->

## Checklist

- [ ] Branch `tipo/<N>-slug` saindo da `develop`, PR para a `develop`
- [ ] `./mvnw verify` verde
- [ ] Nenhuma rota nova responde 500 (erros em Problem Details)
- [ ] Controller sem regra de negócio; injeção por construtor com `final`
- [ ] Entrada e saída por DTO (`XEntrada` / `XResposta`)
- [ ] Javadoc com `@author` e `@since` nas classes novas; sem comentário no meio do código
- [ ] Rotas novas no `requisicoes.http` com o status esperado
- [ ] Mudança de contrato registrada no README (se houver)
