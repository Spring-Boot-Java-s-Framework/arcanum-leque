package br.com.arcanumleque.pessoa.servico;

import br.com.arcanumleque.pessoa.dto.PessoaEntrada;
import br.com.arcanumleque.pessoa.dto.PessoaResposta;
import br.com.arcanumleque.pessoa.excecao.EmailJaCadastradoException;
import br.com.arcanumleque.pessoa.excecao.PessoaNaoEncontradaException;
import br.com.arcanumleque.pessoa.modelo.Pessoa;
import br.com.arcanumleque.pessoa.repositorio.CandidaturaRepository;
import br.com.arcanumleque.pessoa.repositorio.PessoaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras da frente Pessoa. Quando algo não existe ou colide, lança uma exceção
 * (404 ou 409 pelo {@code TratadorDeErros}); o controller só devolve o sucesso.
 *
 * @author Rosane Neckel
 * @since 2026-09-29
 */
@Service
public class PessoaService {

    private static final Logger log = LoggerFactory.getLogger(PessoaService.class);

    private final PessoaRepository pessoaRepository;
    private final CandidaturaRepository candidaturaRepository;

    public PessoaService(PessoaRepository pessoaRepository,
                         CandidaturaRepository candidaturaRepository) {
        this.pessoaRepository = pessoaRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    @Transactional(readOnly = true)
    public List<PessoaResposta> listar() {
        return pessoaRepository.findAll().stream()
                .map(PessoaResposta::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public PessoaResposta buscarPorId(Long id) {
        return PessoaResposta.de(exigirExistente(id));
    }

    @Transactional
    public PessoaResposta criar(PessoaEntrada entrada) {
        if (pessoaRepository.existsByEmail(entrada.email())) {
            throw new EmailJaCadastradoException(entrada.email());
        }

        Pessoa salva = pessoaRepository.save(
                new Pessoa(entrada.nome(), entrada.email(), entrada.area(), entrada.senioridade()));
        log.info("Pessoa criada: id={}", salva.getId());
        return PessoaResposta.de(salva);
    }

    @Transactional
    public PessoaResposta atualizar(Long id, PessoaEntrada entrada) {
        Pessoa pessoa = exigirExistente(id);

        if (pessoaRepository.existsByEmailAndIdNot(entrada.email(), id)) {
            throw new EmailJaCadastradoException(entrada.email());
        }

        pessoa.setNome(entrada.nome());
        pessoa.setEmail(entrada.email());
        pessoa.setArea(entrada.area());
        pessoa.setSenioridade(entrada.senioridade());

        log.info("Pessoa atualizada: id={}", id);
        return PessoaResposta.de(pessoa);
    }

    @Transactional
    public void remover(Long id) {
        exigirExistente(id);

        int candidaturas = candidaturaRepository.apagarTodasDaPessoa(id);
        pessoaRepository.deleteById(id);
        log.info("Pessoa removida: id={}, candidaturas apagadas={}", id, candidaturas);
    }

    private Pessoa exigirExistente(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException(id));
    }
}