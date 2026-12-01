package br.com.arcanumleque.vaga.excecao;

import br.com.arcanumleque.comum.excecao.RecursoNaoEncontradoException;

/**
 * Sinaliza que nenhuma vaga existe com o identificador informado.
 *
 * É lançada pelo {@code VagaService}. Por ser filha de
 * {@link RecursoNaoEncontradoException}, o {@code TratadorDeErros} a converte
 * em HTTP 404 sem precisar conhecê-la.
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
public class VagaNaoEncontradaException extends RecursoNaoEncontradoException {

    /**
     * @param id o identificador procurado
     */
    public VagaNaoEncontradaException(Long id) {
        super("Vaga não encontrada", "Não existe vaga com o id %d.".formatted(id));
    }
}
