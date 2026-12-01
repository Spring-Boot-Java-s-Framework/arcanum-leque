package br.com.arcanumleque.pessoa.controlador;

import br.com.arcanumleque.pessoa.dto.PessoaEntrada;
import br.com.arcanumleque.pessoa.dto.PessoaResposta;
import br.com.arcanumleque.pessoa.servico.PessoaService;

import jakarta.validation.Valid;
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
import java.util.List;

/**
 * Porta de entrada HTTP da frente Pessoa; só delega ao {@link PessoaService}.
 *
 * Rotas:
 *   GET    /pessoas        200
 *   GET    /pessoas/{id}   200 | 404
 *   POST   /pessoas        201 (Location) | 400 | 409 e-mail repetido
 *   PUT    /pessoas/{id}   200 | 400 | 404 | 409
 *   DELETE /pessoas/{id}   204 (apaga as candidaturas junto) | 404
 *
 * @author Rosane Neckel
 * @since 2026-09-29
 */
@RestController
@RequestMapping("/pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    /**
     * @param pessoaService regras da frente Pessoa, injetadas pelo Spring
     */
    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    /**
     * Lista todas as pessoas.
     */
    @GetMapping
    public List<PessoaResposta> listar() {
        return pessoaService.listar();
    }

    /**
     * Devolve uma pessoa pelo id; 404 se não existir.
     */
    @GetMapping("/{id}")
    public PessoaResposta buscarPorId(@PathVariable Long id) {
        return pessoaService.buscarPorId(id);
    }

    /**
     * Cadastra uma pessoa e responde 201 com {@code Location: /pessoas/{id}}.
     */
    @PostMapping
    public ResponseEntity<PessoaResposta> criar(@Valid @RequestBody PessoaEntrada entrada,
                                                UriComponentsBuilder uriBuilder) {
        PessoaResposta criada = pessoaService.criar(entrada);
        URI onde = uriBuilder.path("/pessoas/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(onde).body(criada);
    }

    /**
     * Atualiza todos os campos de uma pessoa existente.
     */
    @PutMapping("/{id}")
    public PessoaResposta atualizar(@PathVariable Long id,
                                    @Valid @RequestBody PessoaEntrada entrada) {
        return pessoaService.atualizar(id, entrada);
    }

    /**
     * Remove a pessoa e responde 204 sem corpo.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        pessoaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
