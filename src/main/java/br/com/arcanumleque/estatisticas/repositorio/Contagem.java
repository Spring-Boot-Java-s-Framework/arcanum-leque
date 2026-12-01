package br.com.arcanumleque.estatisticas.repositorio;

import br.com.arcanumleque.comum.modelo.Senioridade;

/**
 * Uma linha de um {@code group by}: o nome do grupo e quantas vagas ele tem.
 * Criada pelo próprio Hibernate com {@code select new} nas consultas do
 * {@link EstatisticasRepository}.
 *
 * @param nome  nome do grupo ("Dados", "Júnior")
 * @param total quantas vagas há no grupo
 * @author Pedro Brunet
 * @since 2026-12-01
 */
public record Contagem(String nome, Long total) {

    /**
     * Usado na contagem por senioridade: guarda o rótulo ("Júnior"), que é o
     * texto que a API mostra.
     */
    public Contagem(Senioridade senioridade, Long total) {
        this(senioridade.rotulo(), total);
    }
}
