package br.edu.faculdade.pessoa;

public class EmailJaCadastradoException extends RuntimeException {
    private final String email;

    public EmailJaCadastradoException(String email) {
        super("O e-mail '%s' já está cadastrado.".formatted(email));
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
