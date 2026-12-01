package br.com.arcanumleque.pessoa.excecao;

import br.com.arcanumleque.comum.excecao.ConflitoException;

/**
 * Sinaliza que o e-mail já pertence a outra pessoa; vira HTTP 409.
 *
 * @author Rosane Neckel
 * @since 2026-11-29
 */
public class EmailJaCadastradoException extends ConflitoException {

    /**
     * @param email o e-mail que já está em uso
     */
    public EmailJaCadastradoException(String email) {
        super("E-mail já cadastrado", "O e-mail '%s' já está cadastrado.".formatted(email));
    }
}
