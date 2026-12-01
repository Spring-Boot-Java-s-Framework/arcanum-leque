package br.com.arcanumleque.comum.controlador;

import br.com.arcanumleque.comum.excecao.ConflitoException;
import br.com.arcanumleque.comum.excecao.ParametroInvalidoException;
import br.com.arcanumleque.comum.excecao.RecursoNaoEncontradoException;
import br.com.arcanumleque.comum.excecao.RegraDeNegocioException;

import jakarta.validation.ConstraintViolationException;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converte toda exceção que sai de um controller em uma resposta Problem
 * Details (RFC 9457, {@code application/problem+json}).
 *
 * Só conhece as exceções base do pacote {@code comum.excecao}: cada frente cria
 * as próprias exceções como filhas delas, e nenhuma frente nova obriga a mexer
 * aqui.
 *
 * Mapa de status:
 *   400  formato inválido (campos, parâmetros, JSON malformado)
 *   404  {@link RecursoNaoEncontradoException}
 *   409  {@link ConflitoException} e violação de integridade no banco
 *   422  {@link RegraDeNegocioException}
 *   500  qualquer outra coisa (registrada no log, sem detalhe interno na resposta)
 *
 * @author Rosane Neckel
 * @author Pedro Brunet
 * @author Carlos Neto
 * @since 2026-09-29
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    /**
     * 400: campos do corpo que falharam no Bean Validation, um por chave em
     * {@code campos}.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail campoInvalido(MethodArgumentNotValidException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> erros.put(f.getField(), f.getDefaultMessage()));
        return dadosInvalidos("Um ou mais campos estão inválidos.", erros);
    }

    /**
     * 400: parâmetro da URL fora da regra (ex.: {@code area} longa demais).
     * O caminho da violação vem como "buscar.area"; só o trecho depois do
     * último ponto vira a chave.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail parametroInvalido(ConstraintViolationException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v -> {
            String caminho = v.getPropertyPath().toString();
            String parametro = caminho.substring(caminho.lastIndexOf('.') + 1);
            erros.put(parametro, v.getMessage());
        });
        return dadosInvalidos("Um ou mais parâmetros estão inválidos.", erros);
    }

    /**
     * 400: parâmetro da URL com tipo errado (ex.: {@code aceitaIniciante=talvez},
     * {@code /pessoas/abc}). O valor recebido não é ecoado na resposta.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail tipoInvalido(MethodArgumentTypeMismatchException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        erros.put(e.getName(), "valor com tipo inválido");
        return dadosInvalidos("Um ou mais parâmetros estão inválidos.", erros);
    }

    /**
     * 400: corpo que não vira JSON, ou valor que não cabe no tipo do campo
     * (ex.: senioridade inexistente, texto num campo booleano). Quando o
     * Jackson sabe qual campo falhou, ele vai em {@code campos}; o valor
     * recebido não é ecoado. Se quem recusou foi um conversor nosso (como
     * {@code Senioridade}, com {@link ParametroInvalidoException}), a mensagem
     * dele explica o que vale; qualquer outra causa fica com a mensagem genérica.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail corpoIlegivel(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof DatabindException erro && !erro.getPath().isEmpty()
                && erro.getPath().getLast().getPropertyName() != null) {
            String mensagem = erro instanceof ValueInstantiationException
                    && erro.getCause() instanceof ParametroInvalidoException nossa
                    ? nossa.getMessage() : "valor com tipo inválido";
            Map<String, String> erros = new LinkedHashMap<>();
            erros.put(erro.getPath().getLast().getPropertyName(), mensagem);
            return dadosInvalidos("Um ou mais campos estão inválidos.", erros);
        }
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "O corpo da requisição não é um JSON válido para este recurso.");
    }

    /**
     * 400: {@code ?sort=} com um campo que a entidade não tem. Sem este
     * tratamento, o Spring Data estoura na hora da consulta e viraria 500.
     */
    @ExceptionHandler(PropertyReferenceException.class)
    public ProblemDetail ordenacaoInvalida(PropertyReferenceException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        erros.put("sort", "campo de ordenação inexistente: " + e.getPropertyName());
        return dadosInvalidos("Um ou mais parâmetros estão inválidos.", erros);
    }

    /**
     * 400: parâmetro fora do que a API aceita (ordenação não permitida, página
     * longe demais), com o parâmetro em {@code campos}.
     */
    @ExceptionHandler(ParametroInvalidoException.class)
    public ProblemDetail parametroForaDoPermitido(ParametroInvalidoException e) {
        Map<String, String> erros = new LinkedHashMap<>();
        erros.put(e.getParametro(), e.getMessage());
        return dadosInvalidos("Um ou mais parâmetros estão inválidos.", erros);
    }

    /**
     * 400: a URL traz bytes que não são UTF-8 válido (ex.: {@code ?area=Est%E1gio}).
     * O Tomcat recusa ao ler o parâmetro; sem este tratamento viraria 500.
     */
    @ExceptionHandler(InvalidParameterException.class)
    public ProblemDetail parametroComCodificacaoInvalida() {
        return problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "A URL tem caracteres com codificação inválida; use UTF-8.");
    }

    /**
     * 404 para qualquer filha de {@link RecursoNaoEncontradoException}.
     */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RecursoNaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, e.getTitulo(), e.getMessage());
    }

    /**
     * 409 para qualquer filha de {@link ConflitoException}.
     */
    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail conflito(ConflitoException e) {
        return problema(HttpStatus.CONFLICT, e.getTitulo(), e.getMessage());
    }

    /**
     * 409 de rede de segurança: uma restrição do banco (unique, FK) que o
     * service não checou antes.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridade(DataIntegrityViolationException e) {
        log.warn("Violação de integridade no banco", e);
        return problema(HttpStatus.CONFLICT, "Conflito com dados existentes",
                "A operação viola uma restrição dos dados já gravados.");
    }

    /**
     * 422 para regra de negócio violada.
     */
    @ExceptionHandler(RegraDeNegocioException.class)
    public ProblemDetail regraDeNegocio(RegraDeNegocioException e) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", e.getMessage());
    }

    /**
     * Última rede. Exceções do próprio Spring que já sabem seu status (rota
     * inexistente 404, método não permitido 405...) implementam
     * {@link ErrorResponse} e mantêm esse status. O resto é erro nosso: vai
     * para o log completo e o cliente recebe só um 500 genérico.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail inesperado(Exception e) {
        if (e instanceof ErrorResponse respostaDoSpring) {
            return respostaDoSpring.getBody();
        }
        log.error("Erro inesperado", e);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.");
    }

    /**
     * Monta um 400 com o mapa {@code campos} (nome → mensagem).
     */
    private ProblemDetail dadosInvalidos(String detalhe, Map<String, String> campos) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", detalhe);
        problema.setProperty("campos", campos);
        return problema;
    }

    /**
     * Monta o Problem Details com status, título e detalhe.
     */
    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
