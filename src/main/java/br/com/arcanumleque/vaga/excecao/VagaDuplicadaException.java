package br.com.arcanumleque.vaga.excecao;

import br.com.arcanumleque.comum.excecao.ConflitoException;

/**
 * Sinaliza que já existe uma vaga com o mesmo título para a mesma empresa.
 *
 * É lançada pelo {@code VagaService} e, por ser filha de
 * {@link ConflitoException}, vira HTTP 409: o pedido é válido, mas colide com
 * algo que já existe.
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
public class VagaDuplicadaException extends ConflitoException {

    /**
     * @param titulo      título que colidiu
     * @param empresaSlug empresa que já tem uma vaga com esse título
     */
    public VagaDuplicadaException(String titulo, String empresaSlug) {
        super("Vaga duplicada",
                "A empresa '%s' já tem uma vaga chamada '%s'.".formatted(empresaSlug, titulo));
    }
}
