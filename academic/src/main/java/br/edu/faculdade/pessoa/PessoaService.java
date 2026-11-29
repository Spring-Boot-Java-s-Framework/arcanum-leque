package br.edu.faculdade.pessoa;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PessoaService {
    private final PessoaRepository pessoaRepository;

    public PessoaService(PessoaRepository pessoaRepository) {
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional(readOnly = true)
    public List<PessoaRespostaDTO> todasPessoas() {
        return pessoaRepository.findAll().stream()
                .map(PessoaRespostaDTO::toRespostaDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<PessoaRespostaDTO> buscaPessoaPorId(Long id) {
        return pessoaRepository.findById(id)
                .map(PessoaRespostaDTO::toRespostaDTO);
    }

    @Transactional
    public Optional<PessoaRespostaDTO> atualizarPessoa(PessoaEntradaDTO dto, Long id) {
        Pessoa pessoa = pessoaRepository.findById(id).orElse(null);

        if(pessoa != null){
            if (pessoaRepository.existsByEmailAndIdNot(dto.email(), id)) {
                throw new EmailJaCadastradoException(dto.email());
            }

            pessoa.setNome(dto.nome());
            pessoa.setEmail(dto.email());
            pessoa.setArea(dto.area());
            pessoa.setSenioridade(dto.senioridade());

            pessoaRepository.save(pessoa);
        }

        return Optional.ofNullable(pessoa).map(PessoaRespostaDTO::toRespostaDTO);
    }

    @Transactional
    public PessoaRespostaDTO criarPessoa(PessoaEntradaDTO dto) {
        if (pessoaRepository.existsByEmail(dto.email())) {
            throw new EmailJaCadastradoException(dto.email());
        }

        Pessoa pessoa = new Pessoa(
                dto.nome(), dto.email(), dto.area(), dto.senioridade());

        pessoa =  pessoaRepository.save(pessoa);

        return PessoaRespostaDTO.toRespostaDTO(pessoa);
    }

    @Transactional
    public boolean removePessoa(Long id) {
        if (!pessoaRepository.existsById(id)) {
            return false;
        }

        try {
            pessoaRepository.deleteById(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            throw new PessoaVinculadaException(id, e);
        }
    }
}
