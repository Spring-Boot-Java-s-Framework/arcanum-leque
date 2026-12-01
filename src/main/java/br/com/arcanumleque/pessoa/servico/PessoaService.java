package br.com.arcanumleque.pessoa.servico;

import br.com.arcanumleque.pessoa.dto.PessoaEntrada;
import br.com.arcanumleque.pessoa.dto.PessoaResposta;
import br.com.arcanumleque.pessoa.excecao.EmailJaCadastradoException;
import br.com.arcanumleque.pessoa.excecao.PessoaNaoEncontradaException;
import br.com.arcanumleque.pessoa.excecao.PessoaVinculadaException;
import br.com.arcanumleque.pessoa.modelo.Pessoa;
import br.com.arcanumleque.pessoa.repositorio.PessoaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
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

    /**
     * @param pessoaRepository acesso à tabela pessoa, injetado pelo Spring
     */
    public PessoaService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    /**
     * Lista todas as pessoas.
     */
    @Transactional(readOnly = true)
    public List<PessoaResposta> listar() {
        return pessoaRepository.findAll().stream()
                .map(PessoaResposta::de)
                .toList();
    }

    /**
     * Devolve uma pessoa pelo id.
     *
     * @throws PessoaNaoEncontradaException se o id não existir
     */
    @Transactional(readOnly = true)
    public PessoaResposta buscarPorId(Long id) {
        return PessoaResposta.de(exigirExistente(id));
    }

    /**
     * Cadastra uma pessoa nova.
     *
     * @throws EmailJaCadastradoException se o e-mail já estiver em uso
     */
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

    /**
     * Atualiza todos os campos de uma pessoa existente. A entidade já está
     * gerenciada pelo JPA dentro da transação, então as mudanças vão ao banco
     * no commit sem precisar de {@code save}.
     *
     * @throws PessoaNaoEncontradaException se o id não existir
     * @throws EmailJaCadastradoException   se o e-mail for de outra pessoa
     */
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

    /**
     * Remove uma pessoa. O JPA só manda o DELETE ao banco no flush; por isso o
     * flush fica dentro do {@code try}: sem ele, a violação de chave estrangeira
     * estouraria no commit, fora do {@code try}, e viraria 500.
     *
     * @throws PessoaNaoEncontradaException se o id não existir
     * @throws PessoaVinculadaException     se houver registros ligados à pessoa
     */
    @Transactional
    public void remover(Long id) {
        exigirExistente(id);

        try {
            pessoaRepository.deleteById(id);
            pessoaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new PessoaVinculadaException(id, e);
        }
        log.info("Pessoa removida: id={}", id);
    }

    /**
     * Busca a pessoa ou lança 404.
     *
     * @throws PessoaNaoEncontradaException se o id não existir
     */
    private Pessoa exigirExistente(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException(id));
    }
}
