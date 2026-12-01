package br.com.arcanumleque.estatisticas.servico;

import br.com.arcanumleque.comum.modelo.Senioridade;
import br.com.arcanumleque.estatisticas.repositorio.BuscaRepository;
import br.com.arcanumleque.vaga.dto.VagaResposta;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static br.com.arcanumleque.comum.texto.Textos.semAcento;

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
     * Aplica os filtros; filtro {@code null} é ignorado. Área e senioridade
     * ignoram caixa, acento e espaços nas pontas ("dádos" encontra "Dados",
     * "junior" encontra "Júnior"). Uma senioridade desconhecida devolve lista
     * vazia sem ir ao banco. Roda numa transação de leitura porque a resposta
     * lê as tecnologias de cada vaga.
     */
    @Transactional(readOnly = true)
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante) {
        Optional<Senioridade> nivel = Senioridade.talvez(senioridade);
        if (senioridade != null && nivel.isEmpty()) {
            return List.of();
        }
        String areaSemAcento = area == null ? null : semAcento(area);

        return buscaRepository.buscar(areaSemAcento, nivel.orElse(null), aceitaIniciante).stream()
                .map(VagaResposta::de)
                .toList();
    }
}
