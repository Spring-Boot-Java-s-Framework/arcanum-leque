package br.com.arcanumleque.pessoa.repositorio;

import br.com.arcanumleque.pessoa.modelo.Pessoa;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso à tabela {@code pessoa}. O Spring Data gera a implementação a partir
 * dos nomes dos métodos e já registra a interface como bean, por isso não leva
 * {@code @Repository}.
 *
 * @author Rosane Neckel
 * @since 2026-09-29
 */
public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    /**
     * {@code true} se alguma pessoa já usa este e-mail.
     */
    boolean existsByEmail(String email);

    /**
     * {@code true} se outra pessoa (id diferente) já usa este e-mail.
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
