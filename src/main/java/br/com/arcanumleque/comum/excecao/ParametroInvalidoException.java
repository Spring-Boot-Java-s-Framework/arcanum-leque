package br.com.arcanumleque.comum.excecao;

/**
 * Sinaliza um parâmetro ou campo da requisição fora do que a API aceita (ex.:
 * ordenar por um campo que não é ordenável, página longe demais, senioridade
 * desconhecida no corpo). É erro de quem chama: o {@code TratadorDeErros}
 * responde HTTP 400 com o nome em {@code campos}. A mensagem vai para o
 * cliente, então só leva texto escrito por nós.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
public class ParametroInvalidoException extends RuntimeException {

    private final String parametro;

    /**
     * @param parametro nome do parâmetro (vira a chave em {@code campos})
     * @param mensagem  o que está errado nele
     */
    public ParametroInvalidoException(String parametro, String mensagem) {
        super(mensagem);
        this.parametro = parametro;
    }

    /**
     * Nome do parâmetro inválido.
     */
    public String getParametro() {
        return parametro;
    }
}
