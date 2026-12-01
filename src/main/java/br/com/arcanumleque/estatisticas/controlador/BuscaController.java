package br.com.arcanumleque.estatisticas.controlador;

import br.com.arcanumleque.estatisticas.servico.BuscaService;
import br.com.arcanumleque.vaga.dto.VagaResposta;
import br.com.arcanumleque.vaga.modelo.Vaga;

import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Busca de vagas por filtros opcionais: {@code GET /vagas/busca}.
 *
 * {@code @Validated} fica na classe porque é ele que liga o {@code @Size} nos
 * {@code @RequestParam}; parâmetro inválido vira 400 pelo {@code TratadorDeErros}.
 *
 * @author Pedro Brunet
 * @since 2026-10-13
 */
@Validated
@RestController
public class BuscaController {

    private final BuscaService buscaService;

    /**
     * @param buscaService filtros da busca, injetados pelo Spring
     */
    public BuscaController(BuscaService buscaService) {
        this.buscaService = buscaService;
    }

    /**
     * Filtra as vagas. Busca sem resultado responde 200 com lista vazia, não é
     * erro. {@code area} usa o mesmo limite do cadastro ({@link Vaga#AREA_MAX});
     * uma senioridade desconhecida só não encontra nada.
     */
    @GetMapping("/vagas/busca")
    public List<VagaResposta> buscar(
            @RequestParam(required = false) @Size(max = Vaga.AREA_MAX, message = "acima do tamanho máximo da área") String area,
            @RequestParam(required = false) String senioridade,
            @RequestParam(required = false) Boolean aceitaIniciante) {
        return buscaService.buscar(area, senioridade, aceitaIniciante);
    }
}
