package br.com.arcanumleque.vaga.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Uma tecnologia do catálogo (Java, React, SQL...): vira a tabela
 * {@code tecnologia}. O nome é único; o catálogo nasce da carga
 * {@code dados/tecnologias.sql}.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
@Entity
public class Tecnologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String nome;

    /**
     * Exigido pelo JPA para montar a entidade a partir do banco.
     */
    protected Tecnologia() {
    }

    public Long id() {
        return id;
    }

    public String nome() {
        return nome;
    }
}
