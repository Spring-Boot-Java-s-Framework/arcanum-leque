package br.com.arcanumleque.estatisticas.servico;

import br.com.arcanumleque.vaga.dto.VagaResposta;
import br.com.arcanumleque.vaga.repositorio.VagaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static br.com.arcanumleque.comum.texto.Textos.semAcento;

/**
 * Filtros da busca de vagas. Lê direto do {@link VagaRepository} da frente {@code vaga} e
 * devolve no mesmo formato do {@code GET /vagas} ({@link VagaResposta}).
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@Service
public class BuscaService {

    private final VagaRepository vagaRepository;

    /**
     * @param vagaRepository fonte das vagas, injetada pelo Spring
     */
    public BuscaService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    /**
     * Aplica os filtros; filtro {@code null} é ignorado (deixa todas as vagas
     * passarem). Roda numa transação de leitura porque a resposta lê as
     * tecnologias de cada vaga.
     */
    @Transactional(readOnly = true)
    public List<VagaResposta> buscar(String area, String senioridade, Boolean aceitaIniciante) {
        return vagaRepository.findAll().stream()
                .filter(vaga -> area == null || mesmoTexto(vaga.area(), area))
                .filter(vaga -> senioridade == null || mesmoTexto(vaga.senioridade(), senioridade))
                .filter(vaga -> aceitaIniciante == null || vaga.aceitaIniciante() == aceitaIniciante)
                .map(VagaResposta::de)
                .toList();
    }

    /**
     * Compara ignorando caixa, acento e espaços nas pontas: "junior" encontra
     * "Júnior".
     */
    private static boolean mesmoTexto(String valorDaVaga, String filtro) {
        return semAcento(valorDaVaga).equals(semAcento(filtro));
    }
}
