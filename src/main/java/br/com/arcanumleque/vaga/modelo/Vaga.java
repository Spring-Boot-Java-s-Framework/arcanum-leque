package br.com.arcanumleque.vaga.modelo;

import br.com.arcanumleque.comum.modelo.Senioridade;
import br.com.arcanumleque.comum.modelo.SenioridadeConverter;
import br.com.arcanumleque.empresa.modelo.Empresa;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidade JPA da frente Vaga: vira a tabela {@code vaga}. Nunca sai pela API;
 * a saída é sempre {@code VagaResposta}.
 *
 * É uma classe, e não um record, porque o JPA cria o objeto vazio e preenche os
 * campos depois, lendo a linha do banco. Os métodos de leitura mantêm o nome do
 * record antigo ({@code titulo()}, e não {@code getTitulo()}): o JPA lê direto
 * dos campos, porque o {@code @Id} está num campo.
 *
 * A empresa é uma chave estrangeira: a coluna {@code empresa_id} aponta para
 * a tabela {@code empresa}, e o banco recusa uma vaga sem empresa ou com uma
 * empresa que não existe. É muitos-para-um (várias vagas, uma empresa) e
 * preguiçosa ({@code LAZY}): a empresa só é lida do banco quando alguém a
 * usa. Para quem chama a API nada muda: o JSON continua com
 * {@code empresaSlug}.
 *
 * As tecnologias são muitos-para-muitos pela tabela do meio
 * {@code vaga_tecnologia}; a Vaga é o lado dono. {@code Set}, e não
 * {@code List}: a mesma tecnologia duas vezes na mesma vaga não faz sentido.
 * {@code @BatchSize} busca as tecnologias de várias vagas numa consulta só,
 * em vez de uma por vaga (o problema N+1).
 *
 * A senioridade é gravada pelo rótulo ("Júnior"), como a carga
 * {@code dados/vagas.sql} escreve.
 *
 * Os limites de tamanho moram aqui, uma vez só: o {@code VagaService} os usa
 * nas regras, as colunas os usam no banco e a busca de {@code estatisticas}
 * os usa na validação dos filtros.
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
@Entity
public class Vaga {

    public static final int TITULO_MIN = 5;
    public static final int TITULO_MAX = 120;
    public static final int AREA_MAX = 60;
    public static final int LOCAL_MAX = 80;
    public static final int DESCRICAO_MAX = 2000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = TITULO_MAX)
    private String titulo;

    @Column(length = DESCRICAO_MAX)
    private String descricao;

    @Column(nullable = false, length = AREA_MAX)
    private String area;

    @Convert(converter = SenioridadeConverter.class)
    @Column(nullable = false, length = 20)
    private Senioridade senioridade;

    @Column(length = LOCAL_MAX)
    private String local;

    @Column(nullable = false)
    private boolean aceitaIniciante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @ManyToMany
    @JoinTable(name = "vaga_tecnologia",
            joinColumns = @JoinColumn(name = "vaga_id"),
            inverseJoinColumns = @JoinColumn(name = "tecnologia_id"))
    @BatchSize(size = 20)
    private Set<Tecnologia> tecnologias = new HashSet<>();

    /**
     * Exigido pelo JPA para montar a entidade a partir do banco.
     */
    protected Vaga() {
    }

    /**
     * Vaga nova, ainda sem id (o banco gera o id ao salvar).
     */
    public Vaga(String titulo, String descricao, String area, Senioridade senioridade,
                String local, boolean aceitaIniciante, Empresa empresa,
                Set<Tecnologia> tecnologias) {
        trocarDados(titulo, descricao, area, senioridade, local, aceitaIniciante,
                empresa, tecnologias);
    }

    /**
     * Troca todos os dados menos o id: é o que o PUT faz. Dentro de uma
     * transação, o JPA percebe a mudança sozinho e grava no commit, sem
     * {@code save}.
     */
    public void trocarDados(String titulo, String descricao, String area, Senioridade senioridade,
                            String local, boolean aceitaIniciante, Empresa empresa,
                            Set<Tecnologia> tecnologias) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
        this.tecnologias.clear();
        this.tecnologias.addAll(tecnologias);
    }

    public Long id() {
        return id;
    }

    public String titulo() {
        return titulo;
    }

    public String descricao() {
        return descricao;
    }

    public String area() {
        return area;
    }

    public Senioridade senioridade() {
        return senioridade;
    }

    public String local() {
        return local;
    }

    public boolean aceitaIniciante() {
        return aceitaIniciante;
    }

    public Empresa empresa() {
        return empresa;
    }

    public Set<Tecnologia> tecnologias() {
        return tecnologias;
    }
}
