package br.com.arcanumleque.pessoa.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração da frente Pessoa: o contrato de {@code /pessoas}
 * (status, Problem Details e e-mail único) com a aplicação inteira num H2 em
 * memória. Cada teste roda numa transação desfeita no fim.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PessoaApiTest {

    private final MockMvc mvc;

    /**
     * @param mvc cliente HTTP falso, sem subir o servidor
     */
    @Autowired
    PessoaApiTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    /**
     * Corpo JSON de uma pessoa com área e senioridade fixas.
     */
    private static String pessoa(String nome, String email, String senioridade) {
        return """
                {"nome":"%s","email":"%s","area":"Back-end","senioridade":"%s"}
                """.formatted(nome, email, senioridade);
    }

    /**
     * Faz o POST de uma pessoa e devolve o resultado para as verificações.
     */
    private ResultActions criar(String corpo) throws Exception {
        return mvc.perform(post("/pessoas").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    /**
     * Cria uma pessoa válida e devolve o id que o banco gerou.
     */
    private long criarValida(String nome, String email) throws Exception {
        String resposta = criar(pessoa(nome, email, "JUNIOR"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    @Test
    @DisplayName("POST cria com Location e o GET pelo id devolve a mesma pessoa")
    void criarEBuscar() throws Exception {
        long id = criarValida("Ana Souza", "ana@exemplo.com");

        mvc.perform(get("/pessoas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Souza"))
                .andExpect(jsonPath("$.senioridade").value("Júnior"));

        criar(pessoa("Bia Lima", "bia@exemplo.com", "PLENO"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/pessoas/")));
    }

    @Test
    @DisplayName("e-mail já cadastrado responde 409, no POST e no PUT de outra pessoa")
    void emailRepetido() throws Exception {
        criarValida("Ana Souza", "ana@exemplo.com");
        long outra = criarValida("Bia Lima", "bia@exemplo.com");

        criar(pessoa("Ana Clone", "ana@exemplo.com", "PLENO"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("E-mail já cadastrado"));

        mvc.perform(put("/pessoas/" + outra).contentType(MediaType.APPLICATION_JSON)
                        .content(pessoa("Bia Lima", "ana@exemplo.com", "PLENO")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("PUT mantendo o próprio e-mail atualiza e responde 200")
    void atualizarMantendoEmail() throws Exception {
        long id = criarValida("Ana Souza", "ana@exemplo.com");

        mvc.perform(put("/pessoas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(pessoa("Ana Souza Lima", "ana@exemplo.com", "SENIOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana Souza Lima"))
                .andExpect(jsonPath("$.senioridade").value("Sênior"));
    }

    @Test
    @DisplayName("id inexistente responde 404 em Problem Details no GET, no PUT e no DELETE")
    void inexistente() throws Exception {
        mvc.perform(get("/pessoas/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Pessoa não encontrada"));
        mvc.perform(put("/pessoas/999999").contentType(MediaType.APPLICATION_JSON)
                        .content(pessoa("Ninguém Aqui", "ninguem@exemplo.com", "PLENO")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/pessoas/999999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("entrada inválida responde 400: senioridade fora do enum ou em número, campos ausentes, e-mail e id malformados")
    void entradaInvalida() throws Exception {
        criar(pessoa("Ana Souza", "ana@exemplo.com", "NINJA"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        criar("""
                {"nome":"Ana Souza","email":"ana@exemplo.com","area":"Dados","senioridade":0}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senioridade").exists());

        criar("""
                {"nome":"Ana Souza","email":"ana@exemplo.com","senioridade":"PLENO"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.area").exists());

        criar(pessoa("Ana Souza", "nao-e-email", "PLENO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email").exists());

        mvc.perform(get("/pessoas/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.id").exists());
    }

    @Test
    @DisplayName("DELETE responde 204 e o GET seguinte, 404")
    void remover() throws Exception {
        long id = criarValida("Ana Souza", "ana@exemplo.com");

        mvc.perform(delete("/pessoas/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/pessoas/" + id)).andExpect(status().isNotFound());
    }
}
