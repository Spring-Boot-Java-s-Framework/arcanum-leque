package br.com.arcanumleque.pessoa.servico;

import br.com.arcanumleque.comum.excecao.ParametroInvalidoException;
import br.com.arcanumleque.pessoa.dto.CandidaturaEntrada;
import br.com.arcanumleque.pessoa.dto.CandidaturaResposta;
import br.com.arcanumleque.pessoa.dto.CandidaturaLoteEntrada;
import br.com.arcanumleque.pessoa.excecao.CandidaturaDuplicadaException;
import br.com.arcanumleque.pessoa.excecao.CandidaturaNaoEncontradaException;
import br.com.arcanumleque.pessoa.excecao.PessoaNaoEncontradaException;
import br.com.arcanumleque.pessoa.modelo.Candidatura;
import br.com.arcanumleque.pessoa.modelo.Pessoa;
import br.com.arcanumleque.pessoa.repositorio.CandidaturaRepository;
import br.com.arcanumleque.pessoa.repositorio.PessoaRepository;
import br.com.arcanumleque.vaga.modelo.Vaga;
import br.com.arcanumleque.vaga.repositorio.VagaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras das candidaturas de uma pessoa. Pessoa inexistente = 404; vaga
 * inexistente = 400 no campo da vaga; candidatura repetida = 409.
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
@Service
public class CandidaturaService {

    private static final Logger log = LoggerFactory.getLogger(CandidaturaService.class);

    private final CandidaturaRepository candidaturaRepository;
    private final PessoaRepository pessoaRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              PessoaRepository pessoaRepository,
                              VagaRepository vagaRepository) {
        this.candidaturaRepository = candidaturaRepository;
        this.pessoaRepository = pessoaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResposta> listar(Long pessoaId) {
        exigirPessoa(pessoaId);
        return candidaturaRepository.findByPessoaIdOrderByCriadaEm(pessoaId).stream()
                .map(CandidaturaResposta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidaturaResposta buscarPorId(Long pessoaId, Long candidaturaId) {
        return candidaturaRepository.findByIdAndPessoaId(candidaturaId, pessoaId)
                .map(CandidaturaResposta::de)
                .orElseThrow(() -> new CandidaturaNaoEncontradaException(candidaturaId, pessoaId));
    }

    @Transactional
    public CandidaturaResposta criar(Long pessoaId, CandidaturaEntrada entrada) {
        Pessoa pessoa = exigirPessoa(pessoaId);
        Candidatura salva = candidatar(pessoa, entrada.vagaId(), "vagaId");
        log.info("Candidatura criada: id={}, pessoa={}", salva.getId(), pessoaId);
        return CandidaturaResposta.de(salva);
    }

    @Transactional
    public List<CandidaturaResposta> criarEmLote(Long pessoaId, CandidaturaLoteEntrada lote) {
        Pessoa pessoa = exigirPessoa(pessoaId);
        List<CandidaturaResposta> criadas = lote.vagaIds().stream()
                .map(vagaId -> candidatar(pessoa, vagaId, "vagaIds"))
                .map(CandidaturaResposta::de)
                .toList();
        log.info("Lote de candidaturas: pessoa={}, quantidade={}", pessoaId, criadas.size());
        return criadas;
    }

    @Transactional
    public void remover(Long pessoaId, Long candidaturaId) {
        Candidatura candidatura = candidaturaRepository.findByIdAndPessoaId(candidaturaId, pessoaId)
                .orElseThrow(() -> new CandidaturaNaoEncontradaException(candidaturaId, pessoaId));
        candidaturaRepository.delete(candidatura);
        log.info("Candidatura removida: id={}, pessoa={}", candidaturaId, pessoaId);
    }

    private Candidatura candidatar(Pessoa pessoa, Long vagaId, String campo) {
        Vaga vaga = vagaRepository.findById(vagaId)
                .orElseThrow(() -> new ParametroInvalidoException(
                        campo, "Não existe a vaga %d.".formatted(vagaId)));

        if (candidaturaRepository.existsByPessoaIdAndVagaId(pessoa.getId(), vagaId)) {
            throw new CandidaturaDuplicadaException(pessoa.getId(), vagaId);
        }
        return candidaturaRepository.save(new Candidatura(pessoa, vaga));
    }

    private Pessoa exigirPessoa(Long pessoaId) {
        return pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new PessoaNaoEncontradaException(pessoaId));
    }
}
