package br.com.arcanumleque.pessoa.modelo;

import br.com.arcanumleque.comum.modelo.Senioridade;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidade JPA da frente Pessoa: vira a tabela {@code pessoa}. Nunca sai pela
 * API; a saída é sempre {@code PessoaResposta}.
 *
 * É uma classe (e não um record) porque o JPA precisa de construtor vazio e de
 * campos alteráveis. Os getters e setters são só acesso aos campos e por isso
 * não levam Javadoc próprio.
 *
 * @author Rosane Neckel
 * @since 2026-09-29
 */
@Entity
@Table(name = "pessoa")
public class Pessoa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, length = 50)
    private String area;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Senioridade senioridade;

    /**
     * Construtor vazio exigido pelo JPA para montar a entidade a partir do banco.
     */
    public Pessoa() {
    }

    /**
     * Pessoa nova, ainda sem id (o banco gera o id ao salvar).
     */
    public Pessoa(String nome, String email, String area, Senioridade senioridade) {
        this.nome = nome;
        this.email = email;
        this.area = area;
        this.senioridade = senioridade;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getArea() {
        return area;
    }

    public Senioridade getSenioridade() {
        return senioridade;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public void setSenioridade(Senioridade senioridade) {
        this.senioridade = senioridade;
    }
}

