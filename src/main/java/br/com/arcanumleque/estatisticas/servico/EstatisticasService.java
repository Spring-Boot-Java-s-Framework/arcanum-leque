package br.com.arcanumleque.estatisticas.servico;

import br.com.arcanumleque.estatisticas.dto.EstatisticasResposta;
import br.com.arcanumleque.estatisticas.repositorio.Contagem;
import br.com.arcanumleque.estatisticas.repositorio.EstatisticasRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Calcula os números do catálogo. As contagens são feitas no banco pelo
 * {@link EstatisticasRepository}; o service só monta a resposta.
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@Service
public class EstatisticasService {

    private final EstatisticasRepository estatisticasRepository;

    /**
     * @param estatisticasRepository contagens no banco, injetadas pelo Spring
     */
    public EstatisticasService(EstatisticasRepository estatisticasRepository) {
        this.estatisticasRepository = estatisticasRepository;
    }

    /**
     * Total de vagas, quantas aceitam iniciante e as contagens por área e por
     * senioridade (pelo rótulo, "Júnior"). Roda numa transação de leitura para
     * as quatro consultas verem os mesmos dados.
     */
    @Transactional(readOnly = true)
    public EstatisticasResposta calcular() {
        return new EstatisticasResposta(
                estatisticasRepository.count(),
                estatisticasRepository.countByAceitaInicianteTrue(),
                emOrdem(estatisticasRepository.contarPorArea()),
                emOrdem(estatisticasRepository.contarPorSenioridade()));
    }

    /**
     * Passa as contagens para um {@link TreeMap}, que deixa as chaves em ordem
     * alfabética: a resposta é sempre igual para os mesmos dados.
     */
    private static Map<String, Long> emOrdem(List<Contagem> contagens) {
        Map<String, Long> mapa = new TreeMap<>();
        for (Contagem contagem : contagens) {
            mapa.put(contagem.nome(), contagem.total());
        }
        return mapa;
    }
}
