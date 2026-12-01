package br.com.arcanumleque.estatisticas.servico;

import br.com.arcanumleque.comum.modelo.Senioridade;
import br.com.arcanumleque.estatisticas.repositorio.BuscaRepository;
import br.com.arcanumleque.vaga.dto.VagaResposta;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Filtros da busca de vagas. A filtragem é feita no banco pelo
 * {@link BuscaRepository}; a resposta sai no mesmo formato do
 * {@code GET /vagas} ({@link VagaResposta}).
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@Service
public class BuscaService {

    private final BuscaRepository buscaRepository;

    /**
     * @param buscaRepository consulta da busca, injetada pelo Spring
     */
    public BuscaService(BuscaRepository buscaRepository) {
        this.buscaRepository = buscaRepository;
    }

    /**
     * Aplica os filtros; filtro {@code null} é ignorado. A senioridade aceita
     * qualquer grafia ("junior" encontra "Júnior"); uma senioridade
     * desconhecida devolve lista vazia sem ir ao banco. Roda numa transação de
     * leitura porque a resposta lê as tecnologias de cada vaga.
     */
    @Transactional(readOnly = true)
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante) {
        if (senioridade != null && Senioridade.talvez(senioridade).isEmpty()) {
            return List.of();
        }
        Senioridade nivel = Senioridade.talvez(senioridade).orElse(null);
        String areaLimpa = area == null ? null : area.trim();

        return buscaRepository.buscar(areaLimpa, nivel, aceitaIniciante).stream()
                .map(VagaResposta::de)
                .toList();
    }
}
