package br.com.arcanumleque.pessoa.dto;

import br.com.arcanumleque.comum.modelo.Senioridade;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Locale;

/**
 * Contrato de entrada da frente Pessoa (POST e PUT).
 *
 * Os quatro campos são obrigatórios porque as colunas da tabela também são
 * ({@code nullable = false} em {@code Pessoa}). Validar aqui faz o erro sair
 * como 400 com a lista de campos, em vez de estourar no banco.
 *
 * @param nome        nome da pessoa (até 120 caracteres)
 * @param email       e-mail único (até 150 caracteres)
 * @param area        área de interesse (até 50 caracteres)
 * @param senioridade Estágio, Júnior, Pleno ou Sênior, em qualquer grafia
 *                    (ESTAGIARIO e JUNIOR também valem)
 * @author Rosane Neckel
 * @since 2026-09-29
 */
public record PessoaEntrada(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        @Email(message = "O e-mail deve ser válido")
        String email,

        @NotBlank(message = "A área é obrigatória")
        @Size(max = 50, message = "A área deve ter no máximo 50 caracteres")
        String area,

        @NotNull(message = "A senioridade é obrigatória (Estágio, Júnior, Pleno ou Sênior)")
        Senioridade senioridade) {

        public PessoaEntrada {
                if (email != null) {
                        email = email.trim().toLowerCase(Locale.ROOT);
            }
        }
}
