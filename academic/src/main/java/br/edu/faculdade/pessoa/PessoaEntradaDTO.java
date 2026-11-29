package br.edu.faculdade.pessoa;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PessoaEntradaDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,
        @NotBlank(message = "O email é obrigatório")
        @Size(max = 150, message = "O email deve ter no máximo 150 caracteres")
        @Email(message = "O email deve ser válido")
        String email,
        @Size(max = 50, message = "A área deve ter no máximo 50 caracteres")
        String area,
        Senioridade senioridade) {
}
