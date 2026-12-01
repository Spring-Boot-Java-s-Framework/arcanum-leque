package br.com.arcanumleque.pessoa.excecao;

import br.com.arcanumleque.comum.excecao.ConflitoException;

/**
 * Sinaliza que a pessoa tem registros ligados a ela e por isso não pode ser
 * removida; vira HTTP 409.
 *
 * @author Rosane Neckel
 * @since 2026-11-29
 */
public class PessoaVinculadaException extends ConflitoException {

    /**
     * @param id    a pessoa que não pôde ser removida
     * @param causa a violação de integridade vinda do banco
     */
    public PessoaVinculadaException(Long id, Throwable causa) {
        super("Pessoa possui vínculos",
                "A pessoa %d possui vínculos com outros registros e não pode ser removida.".formatted(id),
                causa);
    }
}
