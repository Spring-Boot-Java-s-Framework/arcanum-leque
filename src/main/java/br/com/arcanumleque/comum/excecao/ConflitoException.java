package br.com.arcanumleque.comum.excecao;

/**
 * Base das exceções de conflito: o pedido é válido, mas colide com algo que já
 * existe (vaga duplicada, e-mail já cadastrado, registro com vínculos).
 *
 * O {@code TratadorDeErros} responde HTTP 409 em Problem Details, usando o
 * {@code titulo} como {@code title} e a mensagem como {@code detail}.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public abstract class ConflitoException extends RuntimeException {

    private final String titulo;

    /**
     * @param titulo   título curto do problema (campo {@code title})
     * @param mensagem explicação para o cliente (campo {@code detail})
     */
    protected ConflitoException(String titulo, String mensagem) {
        super(mensagem);
        this.titulo = titulo;
    }

    /**
     * @param titulo   título curto do problema (campo {@code title})
     * @param mensagem explicação para o cliente (campo {@code detail})
     * @param causa    exceção original, preservada para o log
     */
    protected ConflitoException(String titulo, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.titulo = titulo;
    }

    /**
     * Título curto do problema, usado como {@code title} na resposta.
     */
    public String getTitulo() {
        return titulo;
    }
}
