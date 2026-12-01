package br.com.arcanumleque.estatisticas.repositorio;

import br.com.arcanumleque.vaga.modelo.Vaga;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * Contagens das estatísticas, feitas no banco com {@code count} e
 * {@code group by}. Estende {@link Repository} (e não {@code JpaRepository})
 * porque só precisa destes métodos.
 *
 * @author Pedro Brunet
 * @since 2026-12-01
 */
public interface EstatisticasRepository extends Repository<Vaga, Long> {

    /**
     * Total de vagas.
     */
    long count();

    /**
     * Quantas vagas aceitam iniciante. O Spring monta a consulta pelo nome do
     * método.
     */
    long countByAceitaInicianteTrue();

    /**
     * Quantas vagas há em cada área.
     */
    @Query("select new br.com.arcanumleque.estatisticas.repositorio.Contagem(v.area, count(v)) from Vaga v group by v.area")
    List<Contagem> contarPorArea();

    /**
     * Quantas vagas há em cada senioridade.
     */
    @Query("select new br.com.arcanumleque.estatisticas.repositorio.Contagem(v.senioridade, count(v)) from Vaga v group by v.senioridade")
    List<Contagem> contarPorSenioridade();
}
