package br.edu.faculdade.pessoa;

public class PessoaVinculadaException extends RuntimeException {
    private final Long id;

    public PessoaVinculadaException(Long id, Throwable causa) {
        super("A pessoa %d possui vínculos com outros registros e não pode ser removida.".formatted(id), causa);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
