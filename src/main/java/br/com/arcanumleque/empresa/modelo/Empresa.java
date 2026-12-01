package br.com.arcanumleque.empresa.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * DUBLÊ TEMPORÁRIO da entidade Empresa, no formato combinado na issue #21
 * ({@code id} Long, {@code nome}, {@code slug} único, {@code site},
 * {@code descricao}). Existe só na branch da #29, para a chave estrangeira
 * da Vaga compilar e ser testada. Nunca entra na develop: sai com
 * {@code git rebase --onto} quando a #21 do Ian for mergeada.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@Entity
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(length = 200)
    private String site;

    @Column(length = 2000)
    private String descricao;

    /**
     * Exigido pelo JPA para montar a entidade a partir do banco.
     */
    protected Empresa() {
    }

    public Long id() {
        return id;
    }

    public String slug() {
        return slug;
    }
}
