package br.com.arcanumleque.vaga.excecao;

import br.com.arcanumleque.comum.excecao.ConflitoException;

/**
 * Sinaliza que a vaga não pode ser removida porque alguém já se candidatou a
 * ela.
 *
 * É lançada pelo {@code VagaService} antes do delete e, por ser filha de
 * {@link ConflitoException}, vira HTTP 409 com o motivo claro, em vez do 409
 * genérico que a chave estrangeira daria ao gravar o DELETE. Assim nenhuma candidatura
 * some sem a pessoa saber.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
public class VagaComCandidaturasException extends ConflitoException {

    /**
     * @param id id da vaga que tem candidaturas
     */
    public VagaComCandidaturasException(Long id) {
        super("Vaga com candidaturas",
                "A vaga %d tem candidaturas e não pode ser removida.".formatted(id));
    }
}
