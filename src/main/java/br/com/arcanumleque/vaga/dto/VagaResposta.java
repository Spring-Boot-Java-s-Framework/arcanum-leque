package br.com.arcanumleque.vaga.dto;

import br.com.arcanumleque.comum.modelo.Senioridade;
import br.com.arcanumleque.vaga.modelo.Tecnologia;
import br.com.arcanumleque.vaga.modelo.Vaga;

import java.util.List;

/**
 * Contrato de saída: o que a API devolve ao cliente.
 *
 * A conversão {@link Vaga} → {@code VagaResposta} mora aqui, em
 * {@link #de(Vaga)}, e é a única do projeto: a frente {@code vaga} e a busca
 * de {@code estatisticas} chamam o mesmo método, então o formato nunca diverge.
 * Precisa rodar dentro de uma transação, porque lê as tecnologias e a
 * empresa da vaga (as duas vêm do banco sob demanda).
 *
 * @param id              identificador gerado pelo banco
 * @param titulo          nome da vaga
 * @param descricao       texto longo; pode ser {@code null}
 * @param area            área de atuação
 * @param senioridade     Estágio, Júnior, Pleno ou Sênior
 * @param local           modalidade e cidade; pode ser {@code null}
 * @param aceitaIniciante se a vaga aceita quem está começando
 * @param empresaSlug     identificador textual da empresa
 * @param tecnologias     nomes das tecnologias, em ordem alfabética
 * @author Carlos Neto
 * @since 2026-10-13
 */
public record VagaResposta(
    Long id,
    String titulo,
    String descricao,
    String area,
    Senioridade senioridade,
    String local,
    boolean aceitaIniciante,
    String empresaSlug,
    List<String> tecnologias
) {

    /**
     * Converte a entidade no contrato de saída.
     */
    public static VagaResposta de(Vaga v) {
        List<String> nomes = v.tecnologias().stream().map(Tecnologia::nome).sorted().toList();
        return new VagaResposta(v.id(), v.titulo(), v.descricao(), v.area(), v.senioridade(),
                v.local(), v.aceitaIniciante(), v.empresa().slug(), nomes);
    }
}
