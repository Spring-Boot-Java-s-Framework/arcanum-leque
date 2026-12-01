package br.com.arcanumleque.vaga.controlador;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integração da frente Vaga: a aplicação inteira sobe num H2 em
 * memória e as chamadas passam pelo controller, pelo service e pelo banco.
 * Cada teste roda numa transação desfeita no fim, então um não vê os dados do
 * outro.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VagaApiTest {

    private final MockMvc mvc;
    private final JdbcTemplate jdbc;

    /**
     * @param mvc  cliente HTTP falso, sem subir o servidor
     * @param jdbc acesso direto ao banco para montar o catálogo de tecnologias
     */
    @Autowired
    VagaApiTest(MockMvc mvc, JdbcTemplate jdbc) {
        this.mvc = mvc;
        this.jdbc = jdbc;
    }

    /**
     * O catálogo de tecnologias que as vagas dos testes usam.
     */
    @BeforeEach
    void catalogo() {
        jdbc.update("INSERT INTO tecnologia (nome) VALUES ('Java'), ('SQL'), ('React')");
    }

    /**
     * Corpo JSON de uma vaga; {@code extra} é acrescentado no fim do objeto.
     */
    private static String vaga(String titulo, String senioridade, String empresa, String extra) {
        return """
                {"titulo":"%s","area":"Back-end","senioridade":"%s","empresaSlug":"%s"%s}
                """.formatted(titulo, senioridade, empresa, extra);
    }

    /**
     * Faz o POST de uma vaga e devolve o resultado para as verificações.
     */
    private ResultActions criar(String corpo) throws Exception {
        return mvc.perform(post("/vagas").contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    /**
     * Cria uma vaga válida e devolve o id que o banco gerou.
     */
    private long criarValida(String titulo, String empresa) throws Exception {
        String resposta = criar(vaga(titulo, "Júnior", empresa, ""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    @Test
    @DisplayName("GET /vagas devolve uma página ordenada, com o envelope conteudo/pagina/tamanho")
    void listarPaginado() throws Exception {
        criarValida("Vaga Charlie Backend", "aurora-tech");
        criarValida("Vaga Alfa Backend", "aurora-tech");
        criarValida("Vaga Bravo Backend", "aurora-tech");

        mvc.perform(get("/vagas?page=0&size=2&sort=titulo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanho").value(2))
                .andExpect(jsonPath("$.totalDeElementos").value(3))
                .andExpect(jsonPath("$.totalDePaginas").value(2))
                .andExpect(jsonPath("$.conteudo[0].titulo").value("Vaga Alfa Backend"))
                .andExpect(jsonPath("$.conteudo[1].titulo").value("Vaga Bravo Backend"));
    }

    @Test
    @DisplayName("size acima do teto vem 20 por página")
    void tetoDaPagina() throws Exception {
        mvc.perform(get("/vagas?size=100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanho").value(20));
    }

    @Test
    @DisplayName("sort por campo inexistente ou por lista responde 400 com campos.sort")
    void ordenacaoInvalida() throws Exception {
        mvc.perform(get("/vagas?sort=xyz"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.campos.sort").exists());
        mvc.perform(get("/vagas?sort=tecnologias"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.sort").exists());
    }

    @Test
    @DisplayName("página longe demais responde 400, não 500")
    void paginaLongeDemais() throws Exception {
        mvc.perform(get("/vagas?page=2147483647&size=20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.page").exists());
    }

    @Test
    @DisplayName("GET /vagas/{id} inexistente responde 404 em Problem Details")
    void buscarInexistente() throws Exception {
        mvc.perform(get("/vagas/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Vaga não encontrada"));
    }

    @Test
    @DisplayName("POST cria com Location; o mesmo título em outra caixa e sem acento na mesma empresa é 409, com senioridade JUNIOR valendo como Júnior")
    void criarEDuplicar() throws Exception {
        criar(vaga("Pessoa Desenvolvedora Kotlin Júnior", "Júnior", "aurora-tech", ""))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/vagas/")));

        criar(vaga("PESSOA DESENVOLVEDORA KOTLIN JUNIOR", "JUNIOR", "aurora-tech", ""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Vaga duplicada"));

        criar(vaga("Pessoa Desenvolvedora Kotlin Júnior", "Júnior", "nuvem-rosa", ""))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("tecnologias: nome fora do catálogo é 422; caixa e espaços não importam")
    void tecnologias() throws Exception {
        criar(vaga("Vaga Com Cobol", "Pleno", "aurora-tech", ",\"tecnologias\":[\"Cobol\"]"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(containsString("Cobol")));

        criar(vaga("Vaga Com Java", "Pleno", "aurora-tech", ",\"tecnologias\":[\" sql \",\"JAVA\",\"Java\"]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tecnologias", hasItems("Java", "SQL")))
                .andExpect(jsonPath("$.tecnologias.length()").value(2));
    }

    @Test
    @DisplayName("senioridade inexistente responde 400 com campos.senioridade; Sênior aceitando iniciante, 422")
    void regrasDeNegocio() throws Exception {
        criar(vaga("Vaga Ninja Total", "Ninja", "aurora-tech", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senioridade").value(containsString("Use Estágio")));

        criar(vaga("Vaga Senior Iniciante", "Sênior", "aurora-tech", ",\"aceitaIniciante\":true"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    @DisplayName("POST sem campos obrigatórios responde 400 com a lista de campos")
    void camposObrigatorios() throws Exception {
        criar("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.area").exists())
                .andExpect(jsonPath("$.campos.senioridade").exists())
                .andExpect(jsonPath("$.campos.empresaSlug").exists());
    }

    @Test
    @DisplayName("PUT troca os dados e o GET seguinte mostra os dados novos")
    void atualizar() throws Exception {
        long id = criarValida("Vaga Para Atualizar", "aurora-tech");

        mvc.perform(put("/vagas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(vaga("Vaga Atualizada Agora", "Pleno", "aurora-tech", ",\"tecnologias\":[\"React\"]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mvc.perform(get("/vagas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Vaga Atualizada Agora"))
                .andExpect(jsonPath("$.senioridade").value("Pleno"))
                .andExpect(jsonPath("$.tecnologias[0]").value("React"));
    }

    @Test
    @DisplayName("PUT com o título de outra vaga da mesma empresa é 409; manter o próprio título é 200")
    void atualizarDuplicado() throws Exception {
        criarValida("Vaga Primeira Aurora", "aurora-tech");
        long id = criarValida("Vaga Segunda Aurora", "aurora-tech");

        mvc.perform(put("/vagas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(vaga("Vaga Primeira Aurora", "Júnior", "aurora-tech", "")))
                .andExpect(status().isConflict());

        mvc.perform(put("/vagas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(vaga("Vaga Segunda Aurora", "Júnior", "aurora-tech", "")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE responde 204 e, repetido, 404")
    void remover() throws Exception {
        long id = criarValida("Vaga Para Remover", "aurora-tech");

        mvc.perform(delete("/vagas/" + id)).andExpect(status().isNoContent());
        mvc.perform(delete("/vagas/" + id)).andExpect(status().isNotFound());
        mvc.perform(get("/vagas/" + id)).andExpect(status().isNotFound());
    }
}
