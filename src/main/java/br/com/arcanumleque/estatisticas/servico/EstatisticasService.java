package br.com.arcanumleque.estatisticas.servico;

import br.com.arcanumleque.estatisticas.dto.EstatisticasResposta;
import br.com.arcanumleque.vaga.modelo.Vaga;
import br.com.arcanumleque.vaga.repositorio.VagaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Calcula os números do catálogo. Usa o {@link VagaRepository} da frente
 * {@code vaga} direto, porque só precisa ler as vagas.
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@Service
public class EstatisticasService {

    private final VagaRepository vagaRepository;

    /**
     * @param vagaRepository fonte das vagas, injetada pelo Spring
     */
    public EstatisticasService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    /**
     * Agrupa as vagas por área e por senioridade e conta cada grupo. O
     * {@link TreeMap} deixa as chaves em ordem alfabética, então a resposta é
     * sempre igual para os mesmos dados. A senioridade é agrupada pelo rótulo
     * ("Júnior"), o mesmo texto que a API mostra.
     */
    @Transactional(readOnly = true)
    public EstatisticasResposta calcular() {
        List<Vaga> vagas = vagaRepository.findAll();

        long totalDeVagas = vagas.size();

        long aceitamIniciante = vagas.stream()
                .filter(Vaga::aceitaIniciante)
                .count();

        Map<String, Long> porArea = vagas.stream()
                .collect(Collectors.groupingBy(Vaga::area, TreeMap::new, Collectors.counting()));

        Map<String, Long> porSenioridade = vagas.stream()
                .collect(Collectors.groupingBy(vaga -> vaga.senioridade().rotulo(), TreeMap::new, Collectors.counting()));

        return new EstatisticasResposta(totalDeVagas, aceitamIniciante, porArea, porSenioridade);
    }
}
