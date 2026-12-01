package br.com.arcanumleque.pessoa.excecao;

import br.com.arcanumleque.comum.excecao.ConflitoException;

/**
 * Sinaliza que a pessoa já se candidatou a esta vaga; vira HTTP 409.
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public class CandidaturaDuplicadaException extends ConflitoException {

    public CandidaturaDuplicadaException(Long pessoaId, Long vagaId) {
        super("Candidatura duplicada",
                "A pessoa %d já se candidatou à vaga %d.".formatted(pessoaId, vagaId));
    }
}