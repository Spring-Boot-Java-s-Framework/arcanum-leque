package br.com.arcanumleque.pessoa.controlador;

import br.com.arcanumleque.pessoa.dto.CandidaturaEntrada;
import br.com.arcanumleque.pessoa.dto.CandidaturaResposta;
import br.com.arcanumleque.pessoa.dto.CandidaturaLoteEntrada;
import br.com.arcanumleque.pessoa.servico.CandidaturaService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.HttpStatus;

import java.net.URI;
import java.util.List;

/**
 * Porta de entrada HTTP das candidaturas de uma pessoa; só delega ao
 * {@link CandidaturaService}.
 *
 * Rotas:
 *   GET    /pessoas/{pessoaId}/candidaturas                  200 | 404
 *   GET    /pessoas/{pessoaId}/candidaturas/{candidaturaId}  200 | 404
 *   POST   /pessoas/{pessoaId}/candidaturas                  201 (Location) | 400 | 404 | 409
 *   DELETE /pessoas/{pessoaId}/candidaturas/{candidaturaId}  204 | 404
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @GetMapping
    public List<CandidaturaResposta> listar(@PathVariable Long pessoaId) {
        return candidaturaService.listar(pessoaId);
    }

    @GetMapping("/{candidaturaId}")
    public CandidaturaResposta buscarPorId(@PathVariable Long pessoaId,
                                           @PathVariable Long candidaturaId) {
        return candidaturaService.buscarPorId(pessoaId, candidaturaId);
    }

    @PostMapping
    public ResponseEntity<CandidaturaResposta> criar(@PathVariable Long pessoaId,
                                                     @Valid @RequestBody CandidaturaEntrada entrada,
                                                     UriComponentsBuilder uriBuilder) {
        CandidaturaResposta criada = candidaturaService.criar(pessoaId, entrada);
        URI onde = uriBuilder.path("/pessoas/{pessoaId}/candidaturas/{id}")
                .buildAndExpand(pessoaId, criada.id()).toUri();
        return ResponseEntity.created(onde).body(criada);
    }

    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaResposta>> criarEmLote(@PathVariable Long pessoaId,
                                                                 @Valid @RequestBody CandidaturaLoteEntrada lote) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(candidaturaService.criarEmLote(pessoaId, lote));
    }

    @DeleteMapping("/{candidaturaId}")
    public ResponseEntity<Void> remover(@PathVariable Long pessoaId,
                                        @PathVariable Long candidaturaId) {
        candidaturaService.remover(pessoaId, candidaturaId);
        return ResponseEntity.noContent().build();
    }
}
