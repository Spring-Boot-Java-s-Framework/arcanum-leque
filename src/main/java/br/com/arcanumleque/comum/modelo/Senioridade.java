package br.com.arcanumleque.comum.modelo;

import br.com.arcanumleque.comum.excecao.ParametroInvalidoException;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.Optional;

import static br.com.arcanumleque.comum.texto.Textos.semAcento;

/**
 * Nível de experiência, o mesmo para vagas e pessoas: a única fonte da
 * senioridade no projeto.
 *
 * Na entrada, qualquer grafia vale: com ou sem acento, em qualquer caixa, pelo
 * nome da constante ({@code JUNIOR}) ou pelo rótulo ({@code Júnior}). Na saída
 * da API sai sempre o rótulo. Valor desconhecido no corpo de uma requisição
 * responde 400.
 *
 * No banco, a Pessoa grava o nome da constante e a Vaga grava o rótulo
 * ({@code SenioridadeConverter}); por isso os nomes das constantes não
 * mudam: bancos já criados continuam válidos.
 *
 * @author Rosane Neckel
 * @author Carlos Neto
 * @since 2026-12-01
 */
public enum Senioridade {
    ESTAGIARIO("Estágio", true),
    JUNIOR("Júnior", true),
    PLENO("Pleno", false),
    SENIOR("Sênior", false);

    private final String rotulo;
    private final boolean aceitaIniciante;

    /**
     * @param rotulo          como sai na API
     * @param aceitaIniciante se a vaga desse nível pode aceitar iniciante
     */
    Senioridade(String rotulo, boolean aceitaIniciante) {
        this.rotulo = rotulo;
        this.aceitaIniciante = aceitaIniciante;
    }

    /**
     * Como a senioridade aparece para quem usa a API ("Júnior").
     */
    @JsonValue
    public String rotulo() {
        return rotulo;
    }

    /**
     * Se uma vaga desse nível pode aceitar quem está começando: Pleno e Sênior
     * não podem.
     */
    public boolean aceitaIniciante() {
        return aceitaIniciante;
    }

    /**
     * Acha a senioridade de um texto em qualquer grafia: "Júnior", "junior" e
     * "JUNIOR" dão {@link #JUNIOR}; "Estágio" e "ESTAGIARIO" dão
     * {@link #ESTAGIARIO}. Texto desconhecido ou {@code null} dá vazio.
     */
    public static Optional<Senioridade> talvez(String texto) {
        String chave = semAcento(texto);
        return Arrays.stream(values())
                .filter(s -> semAcento(s.name()).equals(chave) || semAcento(s.rotulo).equals(chave))
                .findFirst();
    }

    /**
     * Usado pelo Jackson para ler o JSON de entrada; texto desconhecido vira
     * 400 com {@code campos.senioridade}.
     *
     * @throws ParametroInvalidoException se o texto não for uma senioridade
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Senioridade doJson(String texto) {
        return talvez(texto).orElseThrow(() -> new ParametroInvalidoException("senioridade",
                "Senioridade inválida. Use Estágio, Júnior, Pleno ou Sênior."));
    }
}
