package br.com.arcanumleque;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * O teste do Initializr: a aplicação inteira sobe (beans, entidades,
 * repositórios). Usa o H2 de {@code src/test/resources/application.yml}, sem
 * Supabase e sem {@code .env}.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
@SpringBootTest
class ApplicationTests {

    @Test
    @DisplayName("o contexto Spring sobe com todas as entidades e repositórios")
    void contextLoads() {
    }
}
