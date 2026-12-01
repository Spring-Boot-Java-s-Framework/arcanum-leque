package br.com.arcanumleque.pessoa.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Contrato de entrada de uma candidatura (POST).
 *
 * @param vagaId a vaga em que a pessoa quer se candidatar
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public record CandidaturaEntrada(
        @NotNull(message = "A vaga é obrigatória")
        Long vagaId) {
}