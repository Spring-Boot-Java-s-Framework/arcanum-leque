package br.com.arcanumleque.comum.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Uma página de resultados, no formato que a API escolheu.
 *
 * Não devolvemos o {@code Page} do Spring direto: o JSON dele é detalhe
 * interno do Spring Data e muda entre versões. O contrato é nosso.
 *
 * @param conteudo         os itens desta página
 * @param pagina           número da página, começando em 0
 * @param tamanho          quantos itens cabem numa página
 * @param totalDeElementos quantos itens existem ao todo
 * @param totalDePaginas   quantas páginas existem ao todo
 * @author Carlos Neto
 * @since 2026-11-30
 */
public record Pagina<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalDeElementos,
        int totalDePaginas) {

    /**
     * Converte uma página de entidades numa página de respostas.
     */
    public static <E, T> Pagina<T> de(Page<E> pagina, Function<E, T> conversor) {
        return new Pagina<>(pagina.getContent().stream().map(conversor).toList(),
                pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages());
    }
}
