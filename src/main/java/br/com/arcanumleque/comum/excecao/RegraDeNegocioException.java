package br.com.arcanumleque.comum.excecao;

/**
 * Sinaliza que o pedido está bem formado, mas viola uma regra de negócio
 * (slug inválido, tecnologia fora do catálogo, iniciante em vaga sênior etc.).
 *
 * É lançada pela camada de serviço e traduzida em HTTP 422 pelo
 * {@code TratadorDeErros}. A diferença para a validação dos DTOs é de quem
 * responde: lá é a presença dos campos (400); aqui é o significado dos dados
 * (422).
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
public class RegraDeNegocioException extends RuntimeException {

    /**
     * @param mensagem qual regra foi violada, em linguagem do cliente
     */
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
