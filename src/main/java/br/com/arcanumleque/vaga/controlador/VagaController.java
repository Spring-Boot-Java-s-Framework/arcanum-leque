package br.com.arcanumleque.vaga.controlador;

import br.com.arcanumleque.comum.dto.Pagina;
import br.com.arcanumleque.vaga.dto.VagaEntrada;
import br.com.arcanumleque.vaga.dto.VagaResposta;
import br.com.arcanumleque.vaga.servico.VagaService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

/**
 * Porta de entrada HTTP da frente Vaga: recebe o pedido, chama o
 * {@link VagaService} e devolve a resposta. Nada além disso.
 *
 * Os métodos só chamam o service e montam a resposta HTTP. Não há {@code if},
 * {@code for} nem regra aqui: quando algo dá errado, o service lança uma
 * exceção e o {@code TratadorDeErros} a converte em 400, 404, 409 ou 422.
 *
 * Rotas:
 *   GET    /vagas?page=&size=&sort=  200  página de vagas (até 20 por página)
 *   GET    /vagas/{id}               200  uma vaga            | 404 não existe
 *   POST   /vagas                    201  cria (Location)     | 400 | 409 | 422
 *   PUT    /vagas/{id}               200  troca por completo  | 400 | 404 | 409 | 422
 *   DELETE /vagas/{id}               204  apaga               | 404
 *
 * Só trafegam {@link VagaEntrada} (entra), {@link VagaResposta} e
 * {@link Pagina} (saem); a entidade {@code Vaga} fica do lado de dentro.
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService vagaService;

    /**
     * @param vagaService regras da frente Vaga, injetadas pelo Spring
     */
    public VagaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    /**
     * Lista uma página de vagas. Sem parâmetros: página 0, 10 itens, ordem por
     * id. {@code ?size=} acima de 20 vira 20; {@code ?sort=} com campo que não
     * existe responde 400.
     */
    @GetMapping
    public Pagina<VagaResposta> listar(@PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return vagaService.listar(pageable);
    }

    /**
     * Devolve uma vaga pelo id; 404 se não existir.
     */
    @GetMapping("/{id}")
    public VagaResposta buscarPorId(@PathVariable Long id) {
        return vagaService.buscarPorId(id);
    }

    /**
     * Cria uma vaga e responde 201 com o cabeçalho {@code Location} apontando
     * para {@code /vagas/{id}}.
     */
    @PostMapping
    public ResponseEntity<VagaResposta> criar(@Valid @RequestBody VagaEntrada entrada,
                                              UriComponentsBuilder uriBuilder) {
        VagaResposta salva = vagaService.criar(entrada);
        URI onde = uriBuilder.path("/vagas/{id}").buildAndExpand(salva.id()).toUri();
        return ResponseEntity.created(onde).body(salva);
    }

    /**
     * Atualiza por completo a vaga de um id existente.
     */
    @PutMapping("/{id}")
    public VagaResposta atualizar(@PathVariable Long id,
                                  @Valid @RequestBody VagaEntrada entrada) {
        return vagaService.atualizar(id, entrada);
    }

    /**
     * Remove a vaga e responde 204 sem corpo. {@code ResponseEntity<Void>}
     * porque não há corpo para tipar: devolver o objeto recém-removido sugeriria
     * que ele ainda está lá.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        vagaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
