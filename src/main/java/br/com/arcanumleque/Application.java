package br.com.arcanumleque;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API do Leque de Vagas.
 *
 * Organização por frente (package-by-feature). Cada frente é um pacote-irmão
 * deste ({@code vaga}, {@code pessoa}, {@code estatisticas} e, quando for
 * criada, {@code empresa}) com as camadas em subpacotes:
 *
 *   controlador/  recebe HTTP e só delega (sem regra de negócio)
 *   servico/      regras de negócio
 *   repositorio/  acesso aos dados
 *   modelo/       entidades e dados internos
 *   dto/          contratos de entrada e saída da API
 *   excecao/      exceções da frente (filhas das bases de {@code comum.excecao})
 *
 * O pacote {@code comum} guarda o que todas usam: o {@code TratadorDeErros},
 * as exceções base e utilitários de texto. O container Spring faz toda a
 * ligação por construtor — nenhum {@code new} entre classes do projeto.
 *
 * Controllers e services das frentes de cadastro (CRUD) usam o mesmo
 * vocabulário:
 * {@code listar}, {@code buscarPorId}, {@code criar}, {@code atualizar(id, entrada)}
 * e {@code remover}.
 *
 * @author Carlos Neto
 * @since 2026-08-30
 */
@SpringBootApplication
public class Application {

    /**
     * Sobe o contexto Spring e o servidor HTTP.
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
