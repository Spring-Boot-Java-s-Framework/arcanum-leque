package br.com.arcanumleque.vaga.dto;

import br.com.arcanumleque.comum.modelo.Senioridade;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Contrato de entrada: o que o cliente manda no POST e no PUT.
 *
 * Não tem {@code id}: quem inventa o id é a API, e o cliente não tem onde
 * escrever um. Não é uma regra checando nada, o campo simplesmente não existe e
 * o Jackson descarta o que sobra antes de o nosso código ver.
 *
 * As anotações de validação aqui cuidam só da presença (campo ausente ou em
 * branco) e só valem com {@code @Valid} no controller; falha vira HTTP 400.
 * A senioridade chega já convertida pelo Jackson ({@link Senioridade}):
 * texto desconhecido também é 400. Tamanhos, slug válido, regra do iniciante e
 * duplicidade são verificados num lugar só, o {@code VagaService} (422).
 *
 * {@code aceitaIniciante} é {@code Boolean}, e não {@code boolean}, de
 * propósito: com o primitivo, um corpo sem o campo pode morrer no parse do
 * Jackson (conforme a versão) com 400 genérico, em vez do {@code problem+json}
 * com a lista de campos. Com o objeto, "não respondeu" chega como {@code null}
 * e o service o trata como {@code false}.
 *
 * @param titulo          nome da vaga (obrigatório, até 120 caracteres)
 * @param area            área de atuação (obrigatória)
 * @param senioridade     Estágio, Júnior, Pleno ou Sênior, em qualquer grafia (obrigatória)
 * @param empresaSlug     identificador textual da empresa (obrigatório)
 * @param descricao       texto longo (opcional)
 * @param local           modalidade e cidade (opcional)
 * @param aceitaIniciante se aceita iniciante (opcional; ausente vale {@code false})
 * @param tecnologias     nomes do catálogo, ex.: ["Java", "SQL"] (opcional;
 *                        ausente vale lista vazia)
 * @author Carlos Neto
 * @since 2026-10-13
 */
public record VagaEntrada(
        @NotBlank(message = "O título é obrigatório")
        String titulo,

        @NotBlank(message = "A área é obrigatória")
        String area,

        @NotNull(message = "A senioridade é obrigatória")
        Senioridade senioridade,

        @NotBlank(message = "A empresa é obrigatória")
        String empresaSlug,

        String descricao,
        String local,
        Boolean aceitaIniciante,
        List<String> tecnologias
) { }
