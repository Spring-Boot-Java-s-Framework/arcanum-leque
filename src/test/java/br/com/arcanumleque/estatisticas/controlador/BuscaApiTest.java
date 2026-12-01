package br.com.arcanumleque.estatisticas.controlador;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração da frente Busca e estatísticas: os filtros de
 * {@code /vagas/busca} e os números de {@code /estatisticas} sobre vagas
 * criadas pela própria API. Cada teste roda numa transação desfeita no fim.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BuscaApiTest {

    private final MockMvc mvc;

    /**
     * @param mvc cliente HTTP falso, sem subir o servidor
     */
    @Autowired
    BuscaApiTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    /**
     * Três vagas: duas de Back-end (uma Júnior que aceita iniciante, uma
     * Pleno) e uma de Dados Júnior.
     */
    @BeforeEach
    void vagas() throws Exception {
        criar("Vaga Back Junior", "Back-end", "Júnior", true);
        criar("Vaga Back Pleno", "Back-end", "Pleno", false);
        criar("Vaga Dados Junior", "Dados", "Júnior", false);
    }

    /**
     * Cria uma vaga pela API e confere o 201.
     */
    private void criar(String titulo, String area, String senioridade, boolean aceitaIniciante) throws Exception {
        mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"titulo":"%s","area":"%s","senioridade":"%s","empresaSlug":"aurora-tech","aceitaIniciante":%s}
                        """.formatted(titulo, area, senioridade, aceitaIniciante)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("filtro sem acento e em outra caixa encontra a senioridade com acento")
    void semAcento() throws Exception {
        mvc.perform(get("/vagas/busca?senioridade=JUNIOR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/vagas/busca?area=back-end&aceitaIniciante=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Vaga Back Junior"));
    }

    @Test
    @DisplayName("busca sem resultado responde 200 com lista vazia")
    void semResultado() throws Exception {
        mvc.perform(get("/vagas/busca?area=Blockchain"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("área acima de 60 caracteres e aceitaIniciante que não é booleano respondem 400")
    void parametrosInvalidos() throws Exception {
        mvc.perform(get("/vagas/busca?area=" + "a".repeat(61)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.area").exists());
        mvc.perform(get("/vagas/busca?aceitaIniciante=talvez"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.aceitaIniciante").exists());
    }

    @Test
    @DisplayName("estatísticas contam o total, quem aceita iniciante e agrupam por área e senioridade")
    void estatisticas() throws Exception {
        mvc.perform(get("/estatisticas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeVagas").value(3))
                .andExpect(jsonPath("$.aceitamIniciante").value(1))
                .andExpect(jsonPath("$.porArea.Back-end").value(2))
                .andExpect(jsonPath("$.porArea.Dados").value(1))
                .andExpect(jsonPath("$.porSenioridade['Júnior']").value(2));
    }
}
