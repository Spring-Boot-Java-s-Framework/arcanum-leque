package br.com.arcanumleque.vaga.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Confere no banco, e não na memória do JPA, que o PUT e o DELETE de
 * {@code /vagas} gravam de verdade. Por isso a classe NÃO roda numa transação
 * de teste: cada chamada faz o próprio commit, como em produção, e o
 * {@link JdbcTemplate} lê a linha já gravada. O que foi gravado é apagado
 * depois de cada teste.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
class VagaPersistenciaTest {

    private final MockMvc mvc;
    private final JdbcTemplate jdbc;

    /**
     * @param mvc  cliente HTTP falso, sem subir o servidor
     * @param jdbc acesso direto ao banco, por fora do JPA
     */
    @Autowired
    VagaPersistenciaTest(MockMvc mvc, JdbcTemplate jdbc) {
        this.mvc = mvc;
        this.jdbc = jdbc;
    }

    /**
     * O catálogo de tecnologias que a vaga do teste usa.
     */
    @BeforeEach
    void catalogo() {
        jdbc.update("INSERT INTO tecnologia (nome) VALUES ('Java'), ('React')");
    }

    /**
     * Apaga o que o teste gravou, para não sobrar nada para os outros testes.
     */
    @AfterEach
    void limpar() {
        jdbc.update("DELETE FROM vaga_tecnologia");
        jdbc.update("DELETE FROM vaga");
        jdbc.update("DELETE FROM tecnologia");
    }

    @Test
    @DisplayName("PUT sem save explícito grava no banco no commit, e DELETE apaga a linha e as ligações")
    void atualizarERemoverGravamNoBanco() throws Exception {
        String criada = mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Vaga Gravada Antes","area":"Back-end","senioridade":"Júnior","empresaSlug":"aurora-tech","tecnologias":["Java"]}
                        """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(criada, "$.id")).longValue();

        mvc.perform(put("/vagas/" + id).contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"Vaga Gravada Depois","area":"Back-end","senioridade":"Pleno","empresaSlug":"aurora-tech","tecnologias":["React"]}
                        """))
                .andExpect(status().isOk());

        assertThat(jdbc.queryForObject("SELECT titulo FROM vaga WHERE id = ?", String.class, id))
                .isEqualTo("Vaga Gravada Depois");
        assertThat(jdbc.queryForList("""
                SELECT t.nome FROM vaga_tecnologia vt JOIN tecnologia t ON t.id = vt.tecnologia_id
                WHERE vt.vaga_id = ?""", String.class, id))
                .containsExactly("React");

        mvc.perform(delete("/vagas/" + id)).andExpect(status().isNoContent());

        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM vaga WHERE id = ?", Long.class, id)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM vaga_tecnologia WHERE vaga_id = ?", Long.class, id)).isZero();
    }
}
