package br.com.arcanumleque.pessoa.modelo;

import br.com.arcanumleque.vaga.modelo.Vaga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Entidade JPA da candidatura: liga uma {@link Pessoa} a uma {@link Vaga} e
 * guarda quando isso aconteceu. É entidade (e não um {@code @ManyToMany})
 * justamente por guardar esse dado a mais, o {@code criadaEm}.
 *
 * A restrição única no par (pessoa, vaga) garante, no próprio banco, uma só
 * candidatura por pessoa em cada vaga.
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
@Entity
@Table(name = "candidatura",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_candidatura_pessoa_vaga",
                columnNames = {"pessoa_id", "vaga_id"}))
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;


    protected Candidatura() {
    }

    public Candidatura(Pessoa pessoa, Vaga vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.criadaEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public Vaga getVaga() {
        return vaga;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}