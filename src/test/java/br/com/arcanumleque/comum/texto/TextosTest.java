package br.com.arcanumleque.comum.texto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste de unidade de {@link Textos}: sem Spring e sem banco, só a função.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
class TextosTest {

    @ParameterizedTest(name = "\"{0}\" vira \"{1}\"")
    @CsvSource({
            "Júnior, junior",
            "' JUNIOR ', junior",
            "Estágio, estagio",
            "SÊNIOR, senior",
            "Back-end, back-end"
    })
    @DisplayName("semAcento tira acento, caixa e espaços das pontas")
    void normaliza(String entrada, String esperado) {
        assertThat(Textos.semAcento(entrada)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("semAcento de null é texto vazio, não NullPointerException")
    void nulo() {
        assertThat(Textos.semAcento(null)).isEmpty();
    }
}
