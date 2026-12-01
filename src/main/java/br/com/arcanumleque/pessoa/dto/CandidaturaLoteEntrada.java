package br.com.arcanumleque.pessoa.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Contrato de entrada do lote de candidaturas (POST .../lote): de 1 a 10 vagas
 * de uma vez.
 *
 * @param vagaIds as vagas em que a pessoa quer se candidatar
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public record CandidaturaLoteEntrada(
        @NotEmpty(message = "Informe ao menos uma vaga")
        @Size(max = 10, message = "No máximo 10 vagas por vez")
        List<@NotNull(message = "O id da vaga não pode ser nulo") Long> vagaIds) {
}