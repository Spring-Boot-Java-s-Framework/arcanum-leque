package br.com.arcanumleque.pessoa.dto;

import br.com.arcanumleque.pessoa.modelo.Candidatura;

import java.time.LocalDateTime;

/**
 * Contrato de saída de uma candidatura: plano, só com o que interessa da vaga.
 *
 * @param id          identificador da candidatura
 * @param vagaId      a vaga
 * @param vagaTitulo  título da vaga
 * @param empresaSlug empresa que publicou a vaga
 * @param criadaEm    quando a candidatura foi feita
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public record CandidaturaResposta(Long id,
                                  Long vagaId,
                                  String vagaTitulo,
                                  String empresaSlug,
                                  LocalDateTime criadaEm) {

     public static CandidaturaResposta de(Candidatura candidatura) {
        return new CandidaturaResposta(
                candidatura.getId(),
                candidatura.getVaga().id(),
                candidatura.getVaga().titulo(),
                candidatura.getVaga().empresaSlug(),
                candidatura.getCriadaEm());
    }
}
