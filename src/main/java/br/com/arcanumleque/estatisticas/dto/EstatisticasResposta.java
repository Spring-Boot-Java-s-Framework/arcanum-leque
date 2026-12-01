package br.com.arcanumleque.estatisticas.dto;

import java.util.Map;

/**
 * O que o {@code GET /estatisticas} devolve. Todas as contagens são
 * {@code long}, como o {@code count()} do stream.
 *
 * @param totalDeVagas     quantas vagas existem
 * @param aceitamIniciante quantas aceitam quem está começando
 * @param porArea          contagem por área, em ordem alfabética
 * @param porSenioridade   contagem por senioridade, em ordem alfabética
 * @author Pedro Brunet
 * @since 2026-10-13
 */
public record EstatisticasResposta(
        long totalDeVagas,
        long aceitamIniciante,
        Map<String, Long> porArea,
        Map<String, Long> porSenioridade) {
}
