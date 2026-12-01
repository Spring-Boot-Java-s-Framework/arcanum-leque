package br.com.arcanumleque.estatisticas.controlador;

import br.com.arcanumleque.estatisticas.dto.EstatisticasResposta;
import br.com.arcanumleque.estatisticas.servico.EstatisticasService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Números do catálogo: {@code GET /estatisticas}.
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@RestController
public class EstatisticasController {

    private final EstatisticasService estatisticasService;

    /**
     * @param estatisticasService cálculo dos números, injetado pelo Spring
     */
    public EstatisticasController(EstatisticasService estatisticasService) {
        this.estatisticasService = estatisticasService;
    }

    /**
     * Total de vagas, quantas aceitam iniciante e as contagens por área e por
     * senioridade.
     */
    @GetMapping("/estatisticas")
    public EstatisticasResposta estatisticas() {
        return estatisticasService.calcular();
    }
}
