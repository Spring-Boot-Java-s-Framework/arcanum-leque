package br.com.arcanumleque.comum.excecao;

/**
 * Base das exceções "não existe": qualquer frente que procura algo pelo id ou
 * pelo slug e não encontra lança uma filha desta classe.
 *
 * O {@code TratadorDeErros} trata esta classe uma vez só e responde HTTP 404 em
 * Problem Details. Assim o tratador não precisa conhecer as exceções de cada
 * frente, e uma frente nova não obriga a editar o tratador.
 *
 * O {@code titulo} vira o campo {@code title} da resposta (ex.: "Vaga não
 * encontrada"); a mensagem vira o {@code detail}.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public abstract class RecursoNaoEncontradoException extends RuntimeException {

    private final String titulo;

    /**
     * @param titulo   título curto do problema (campo {@code title})
     * @param mensagem explicação para o cliente (campo {@code detail})
     */
    protected RecursoNaoEncontradoException(String titulo, String mensagem) {
        super(mensagem);
        this.titulo = titulo;
    }

    /**
     * Título curto do problema, usado como {@code title} na resposta.
     */
    public String getTitulo() {
        return titulo;
    }
}
