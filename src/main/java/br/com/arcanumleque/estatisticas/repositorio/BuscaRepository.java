package br.com.arcanumleque.estatisticas.repositorio;

import br.com.arcanumleque.comum.modelo.Senioridade;
import br.com.arcanumleque.vaga.modelo.Vaga;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Consulta da busca de vagas, feita direto no banco. Estende {@link Repository}
 * (e não {@code JpaRepository}) porque a busca só precisa deste método.
 *
 * @author Pedro Brunet
 * @since 2026-12-01
 */
public interface BuscaRepository extends Repository<Vaga, Long> {

    /**
     * Vagas que passam em todos os filtros, em ordem de id. Filtro
     * {@code null} é ignorado.
     *
     * A área ignora caixa e acento: o banco deixa a área da vaga em
     * minúsculas e troca as letras acentuadas pelas sem acento com
     * {@code translate} (existe no PostgreSQL e no H2 dos testes); o filtro já
     * chega assim do service ("Dádos" encontra "Dados"). O
     * {@code cast(:area as String)} diz ao PostgreSQL o tipo do parâmetro; sem
     * ele, área nula dá erro.
     */
    @Query("""
            select v from Vaga v
            where (cast(:area as String) is null
                   or function('translate', lower(v.area), 'áàâãäéèêëíìîïóòôõöúùûüçñ', 'aaaaaeeeeiiiiooooouuuucn')
                      = cast(:area as String))
              and (:senioridade is null or v.senioridade = :senioridade)
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") Senioridade senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante);
}
