package br.com.arcanumleque.pessoa.dto;

import br.com.arcanumleque.pessoa.modelo.Pessoa;
import br.com.arcanumleque.pessoa.modelo.Senioridade;

/**
 * Contrato de saída da frente Pessoa. A entidade {@link Pessoa} nunca sai pela
 * API; quem a converte é {@link #de(Pessoa)}.
 *
 * @param id          identificador gerado pelo banco
 * @param nome        nome da pessoa
 * @param email       e-mail
 * @param area        área de interesse
 * @param senioridade nível de experiência
 * @author Rosane Neckel
 * @since 2026-09-29
 */
public record PessoaResposta(Long id,
                             String nome,
                             String email,
                             String area,
                             Senioridade senioridade) {

    /**
     * Converte a entidade no contrato de saída.
     */
    public static PessoaResposta de(Pessoa pessoa) {
        return new PessoaResposta(
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getArea(),
                pessoa.getSenioridade());
    }
}
