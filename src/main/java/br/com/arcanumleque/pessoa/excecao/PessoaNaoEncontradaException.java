package br.com.arcanumleque.pessoa.excecao;

import br.com.arcanumleque.comum.excecao.RecursoNaoEncontradoException;

/**
 * Sinaliza que nenhuma pessoa existe com o id informado; vira HTTP 404 em
 * Problem Details.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public class PessoaNaoEncontradaException extends RecursoNaoEncontradoException {

    /**
     * @param id o identificador procurado
     */
    public PessoaNaoEncontradaException(Long id) {
        super("Pessoa não encontrada", "Não existe pessoa com o id %d.".formatted(id));
    }
}
