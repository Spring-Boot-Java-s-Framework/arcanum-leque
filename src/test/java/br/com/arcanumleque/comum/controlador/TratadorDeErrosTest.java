package br.com.arcanumleque.comum.controlador;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes do {@link TratadorDeErros}: o que não é de nenhuma frente (rota
 * inexistente, método e formato errados, JSON quebrado, erro inesperado) sai
 * em Problem Details e sem detalhe interno.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TratadorDeErrosTest.RotaQueFalha.class)
class TratadorDeErrosTest {

    private final MockMvc mvc;

    /**
     * @param mvc cliente HTTP falso, sem subir o servidor
     */
    @Autowired
    TratadorDeErrosTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    /**
     * Rota que só existe neste teste e lança um erro que nenhuma regra prevê.
     *
     * @author Carlos Neto
     * @since 2026-12-01
     */
    @RestController
    static class RotaQueFalha {

        /**
         * Simula um bug: a mensagem não pode chegar ao cliente.
         */
        @GetMapping("/teste/falha")
        String falhar() {
            throw new IllegalStateException("segredo-interno");
        }
    }

    @Test
    @DisplayName("rota inexistente e /error respondem 404 em Problem Details")
    void rotaInexistente() throws Exception {
        mvc.perform(get("/nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(get("/error"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("método não permitido responde 405 e formato não suportado, 415")
    void metodoEFormato() throws Exception {
        mvc.perform(patch("/vagas"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mvc.perform(post("/vagas").contentType(MediaType.TEXT_PLAIN).content("oi"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @DisplayName("JSON malformado responde 400 com título Dados inválidos")
    void jsonMalformado() throws Exception {
        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("{\"titulo\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Dados inválidos"));
    }

    @Test
    @DisplayName("erro inesperado responde 500 genérico, sem vazar a mensagem interna")
    void erroInesperado() throws Exception {
        mvc.perform(get("/teste/falha"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(content().string(not(containsString("segredo-interno"))));
    }
}
