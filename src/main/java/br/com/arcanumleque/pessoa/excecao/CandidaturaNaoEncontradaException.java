package br.com.arcanumleque.pessoa.excecao;

import br.com.arcanumleque.comum.excecao.RecursoNaoEncontradoException;

/**
 * Sinaliza que a candidatura não existe ou é de outra pessoa; vira HTTP 404.
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public class CandidaturaNaoEncontradaException extends RecursoNaoEncontradoException {

    public CandidaturaNaoEncontradaException(Long candidaturaId, Long pessoaId) {
        super("Candidatura não encontrada",
                "A pessoa %d não tem a candidatura %d.".formatted(pessoaId, candidaturaId));
    }
}
