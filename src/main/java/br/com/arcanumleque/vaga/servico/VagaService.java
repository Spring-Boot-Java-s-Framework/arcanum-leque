package br.com.arcanumleque.vaga.servico;

import br.com.arcanumleque.comum.dto.Pagina;
import br.com.arcanumleque.comum.excecao.ParametroInvalidoException;
import br.com.arcanumleque.comum.excecao.RegraDeNegocioException;
import br.com.arcanumleque.vaga.dto.VagaEntrada;
import br.com.arcanumleque.vaga.dto.VagaResposta;
import br.com.arcanumleque.vaga.excecao.VagaDuplicadaException;
import br.com.arcanumleque.vaga.excecao.VagaNaoEncontradaException;
import br.com.arcanumleque.vaga.modelo.Tecnologia;
import br.com.arcanumleque.vaga.modelo.Vaga;
import br.com.arcanumleque.vaga.repositorio.TecnologiaRepository;
import br.com.arcanumleque.vaga.repositorio.VagaRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static br.com.arcanumleque.comum.texto.Textos.semAcento;

/**
 * Camada de serviço da frente Vaga: é aqui que moram as regras de negócio, a
 * validação semântica e a tradução entre os contratos.
 *
 * O fluxo é sempre o mesmo: o controller entrega um {@link VagaEntrada}; o
 * service o valida, normaliza e grava como {@link Vaga} pelo
 * {@link VagaRepository}; o resultado volta como {@link VagaResposta}. O
 * controller nunca vê a entidade.
 *
 * Regras aplicadas:
 * - Texto: todos os campos têm espaços das pontas removidos; os tamanhos
 *   (título, área, local, descrição) são as constantes de {@link Vaga}.
 * - Senioridade: só {@code Estágio}, {@code Júnior}, {@code Pleno}
 *   ou {@code Sênior}; aceita grafia sem acento e qualquer caixa, e grava a
 *   forma canônica.
 * - Empresa: o slug precisa ser minúsculo, com letras, números e
 *   hifens ({@code aurora-tech}).
 * - Iniciante: vaga {@code Pleno} ou {@code Sênior} não pode aceitar
 *   iniciante; quando o campo não é enviado, vale {@code false}.
 * - Tecnologias: só nomes do catálogo ({@code dados/tecnologias.sql}).
 * - Duplicidade: a mesma empresa não pode ter duas vagas com o mesmo
 *   título (ignorando caixa e acento); gera {@link VagaDuplicadaException}
 *   (HTTP 409).
 *
 * Cada método público roda numa transação: a leitura das tecnologias (que o
 * JPA busca sob demanda) e a gravação acontecem dentro dela.
 *
 * @author Carlos Neto
 * @since 2026-10-13
 */
@Service
public class VagaService {

    private static final Logger log = LoggerFactory.getLogger(VagaService.class);

    private static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");

    private static final Map<String, String> SENIORIDADES = Map.of(
            "estagio", "Estágio",
            "junior", "Júnior",
            "pleno", "Pleno",
            "senior", "Sênior");

    private static final List<String> SENIORIDADES_SEM_INICIANTE = List.of("Pleno", "Sênior");

    private static final Set<String> ORDENAVEIS =
            Set.of("id", "titulo", "area", "senioridade", "local", "aceitaIniciante", "empresaSlug");

    private static final int MAX_TECNOLOGIAS = 20;
    private static final int TECNOLOGIA_MAX = 60;

    private final VagaRepository vagaRepository;
    private final TecnologiaRepository tecnologiaRepository;

    /**
     * Recebe os repositórios por construtor; quem chama é o Spring.
     *
     * @param vagaRepository       onde as vagas ficam guardadas
     * @param tecnologiaRepository o catálogo de tecnologias
     */
    public VagaService(VagaRepository vagaRepository, TecnologiaRepository tecnologiaRepository) {
        this.vagaRepository = vagaRepository;
        this.tecnologiaRepository = tecnologiaRepository;
    }

    /**
     * Lista uma página de vagas. Tamanho e ordenação vêm do cliente
     * ({@code ?page=&size=&sort=}); o teto de tamanho é configurado no
     * {@code application.yml}.
     *
     * Só os campos simples da vaga são ordenáveis (lista de permitidos):
     * ordenar por uma coleção, como {@code tecnologias}, faria o banco juntar
     * as tabelas e sumir com as vagas sem tecnologia. Uma página tão longe que
     * o deslocamento passa do maior inteiro também é recusada.
     *
     * @throws ParametroInvalidoException se a ordenação ou a página não forem aceitas
     */
    @Transactional(readOnly = true)
    public Pagina<VagaResposta> listar(Pageable pageable) {
        pageable.getSort().forEach(ordem -> {
            if (!ORDENAVEIS.contains(ordem.getProperty())) {
                throw new ParametroInvalidoException("sort",
                        "Não dá para ordenar por esse campo. Use: " + String.join(", ", ORDENAVEIS.stream().sorted().toList()) + ".");
            }
        });
        if (pageable.isPaged() && pageable.getOffset() > Integer.MAX_VALUE - pageable.getPageSize()) {
            throw new ParametroInvalidoException("page", "Página fora do limite.");
        }
        return Pagina.de(vagaRepository.findAll(pageable), VagaResposta::de);
    }

    /**
     * Busca uma vaga pelo identificador.
     *
     * @throws VagaNaoEncontradaException se não existir vaga com esse id
     */
    @Transactional(readOnly = true)
    public VagaResposta buscarPorId(Long id) {
        return VagaResposta.de(exigirExistente(id));
    }

    /**
     * Cria uma vaga nova. O id é gerado pelo banco, nunca pelo cliente.
     *
     * @throws RegraDeNegocioException  se algum dado violar as regras de negócio
     * @throws VagaDuplicadaException   se a empresa já tiver vaga com o mesmo título
     */
    @Transactional
    public VagaResposta criar(VagaEntrada entrada) {
        Dados dados = validar(entrada);
        exigirSemDuplicidade(null, dados.titulo(), dados.empresaSlug());

        Vaga salva = vagaRepository.save(new Vaga(dados.titulo(), dados.descricao(), dados.area(),
                dados.senioridade(), dados.local(), dados.aceitaIniciante(), dados.empresaSlug(),
                dados.tecnologias()));
        log.info("Vaga criada: id={} empresa={}", salva.id(), salva.empresaSlug());
        return VagaResposta.de(salva);
    }

    /**
     * Substitui por completo a vaga de um id existente, preservando o id. Não
     * chama {@code save}: a entidade carregada está gerenciada pela transação,
     * e o JPA grava a mudança no commit (o UPDATE aparece no log).
     *
     * @throws VagaNaoEncontradaException  se não existir vaga com esse id
     * @throws RegraDeNegocioException     se algum dado for inválido
     * @throws VagaDuplicadaException      se a troca colidir com outra vaga da empresa
     */
    @Transactional
    public VagaResposta atualizar(Long id, VagaEntrada entrada) {
        Vaga vaga = exigirExistente(id);
        Dados dados = validar(entrada);
        exigirSemDuplicidade(id, dados.titulo(), dados.empresaSlug());

        vaga.trocarDados(dados.titulo(), dados.descricao(), dados.area(), dados.senioridade(),
                dados.local(), dados.aceitaIniciante(), dados.empresaSlug(), dados.tecnologias());
        log.info("Vaga atualizada: id={}", id);
        return VagaResposta.de(vaga);
    }

    /**
     * Remove a vaga de um id existente; as ligações com tecnologias saem junto.
     *
     * @throws VagaNaoEncontradaException se não existir vaga com esse id
     */
    @Transactional
    public void remover(Long id) {
        vagaRepository.delete(exigirExistente(id));
        log.info("Vaga removida: id={}", id);
    }

    /**
     * Busca a vaga ou lança 404.
     *
     * @throws VagaNaoEncontradaException se não existir vaga com esse id
     */
    private Vaga exigirExistente(Long id) {
        return vagaRepository.findById(id).orElseThrow(() -> new VagaNaoEncontradaException(id));
    }

    /**
     * Valida e normaliza a entrada. {@code aceitaIniciante} usa
     * {@code Boolean.TRUE.equals}: {@code null}, que é como "não respondeu"
     * chega, vira {@code false}.
     *
     * @throws RegraDeNegocioException se algum dado violar as regras de negócio
     */
    private Dados validar(VagaEntrada entrada) {
        if (entrada == null) {
            throw new RegraDeNegocioException("Os dados da vaga são obrigatórios.");
        }

        String titulo = limitar("título", entrada.titulo(), Vaga.TITULO_MIN, Vaga.TITULO_MAX);
        String area = limitar("área", entrada.area(), 1, Vaga.AREA_MAX);
        String senioridade = senioridadeCanonica(entrada.senioridade());
        String empresaSlug = slugValido(entrada.empresaSlug());
        String local = opcional("local", entrada.local(), Vaga.LOCAL_MAX);
        String descricao = opcional("descrição", entrada.descricao(), Vaga.DESCRICAO_MAX);

        boolean aceitaIniciante = Boolean.TRUE.equals(entrada.aceitaIniciante());
        if (aceitaIniciante && SENIORIDADES_SEM_INICIANTE.contains(senioridade)) {
            throw new RegraDeNegocioException(
                    "Vaga de senioridade %s não pode aceitar iniciante.".formatted(senioridade));
        }

        return new Dados(titulo, descricao, area, senioridade, local, aceitaIniciante,
                empresaSlug, tecnologiasDoCatalogo(entrada.tecnologias()));
    }

    /**
     * Apara o texto e confere os limites de tamanho. Recusa o caractere nulo
     * ({@code \u0000}), que o PostgreSQL não aceita em texto e que, sem esta
     * checagem, só estouraria no banco.
     *
     * @throws RegraDeNegocioException se ficar menor que o mínimo, maior que o
     *                                 máximo ou tiver caractere nulo
     */
    private String limitar(String campo, String valor, int minimo, int maximo) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.indexOf('\u0000') >= 0) {
            throw new RegraDeNegocioException(
                    "O campo '%s' tem um caractere inválido.".formatted(campo));
        }
        if (texto.length() < minimo) {
            throw new RegraDeNegocioException(
                    "O campo '%s' precisa ter pelo menos %d caractere(s).".formatted(campo, minimo));
        }
        if (texto.length() > maximo) {
            throw new RegraDeNegocioException(
                    "O campo '%s' não pode passar de %d caracteres.".formatted(campo, maximo));
        }
        return texto;
    }

    /**
     * Campo opcional: vazio vira {@code null}; se vier preenchido, respeita o limite.
     */
    private String opcional(String campo, String valor, int maximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return limitar(campo, valor, 1, maximo);
    }

    /**
     * Converte qualquer grafia (com ou sem acento, qualquer caixa) para a forma
     * canônica: Estágio, Júnior, Pleno ou Sênior.
     *
     * @throws RegraDeNegocioException se não for uma senioridade conhecida
     */
    private String senioridadeCanonica(String valor) {
        String canonica = SENIORIDADES.get(semAcento(valor));
        if (canonica == null) {
            throw new RegraDeNegocioException(
                    "Senioridade inválida. Use Estágio, Júnior, Pleno ou Sênior.");
        }
        return canonica;
    }

    /**
     * Normaliza o slug para minúsculas e confere o formato {@code aurora-tech}.
     *
     * @throws RegraDeNegocioException se o slug tiver caracteres fora do padrão
     */
    private String slugValido(String valor) {
        String slug = valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
        if (!SLUG.matcher(slug).matches()) {
            throw new RegraDeNegocioException(
                    "O slug da empresa deve ter só letras minúsculas, números e hifens (ex.: aurora-tech).");
        }
        return slug;
    }

    /**
     * Troca os nomes pelas tecnologias do catálogo, ignorando caixa e acento
     * ("sql" encontra "SQL"). Lista ausente vira conjunto vazio; repetidos
     * contam uma vez. O catálogo é pequeno, então é lido inteiro de uma vez.
     * Limites (quantidade e tamanho de cada nome) impedem que a resposta de
     * erro devolva entradas enormes.
     *
     * @throws RegraDeNegocioException se houver nomes demais, nome longo demais
     *                                 ou algum nome fora do catálogo
     */
    private Set<Tecnologia> tecnologiasDoCatalogo(List<String> nomes) {
        if (nomes == null || nomes.isEmpty()) {
            return new HashSet<>();
        }
        if (nomes.size() > MAX_TECNOLOGIAS) {
            throw new RegraDeNegocioException(
                    "Uma vaga pode ter no máximo %d tecnologias.".formatted(MAX_TECNOLOGIAS));
        }
        Map<String, Tecnologia> catalogo = tecnologiaRepository.findAll().stream()
                .collect(Collectors.toMap(t -> semAcento(t.nome()), t -> t));
        Set<Tecnologia> encontradas = new HashSet<>();
        List<String> desconhecidas = new ArrayList<>();
        for (String nome : nomes) {
            String limpo = nome == null ? "" : nome.trim();
            if (limpo.length() > TECNOLOGIA_MAX) {
                throw new RegraDeNegocioException(
                        "O nome de uma tecnologia não pode passar de %d caracteres.".formatted(TECNOLOGIA_MAX));
            }
            Tecnologia achada = catalogo.get(semAcento(limpo));
            if (achada != null) {
                encontradas.add(achada);
            } else if (!desconhecidas.contains(limpo)) {
                desconhecidas.add(limpo);
            }
        }
        if (!desconhecidas.isEmpty()) {
            throw new RegraDeNegocioException(
                    "Tecnologia fora do catálogo: %s.".formatted(String.join(", ", desconhecidas)));
        }
        return encontradas;
    }

    /**
     * Impede duas vagas com o mesmo título (ignorando caixa e acento) na mesma
     * empresa; a própria vaga, numa atualização, não conta.
     *
     * @throws VagaDuplicadaException se já existir outra vaga igual
     */
    private void exigirSemDuplicidade(Long idAtual, String titulo, String empresaSlug) {
        String tituloChave = semAcento(titulo);
        boolean existe = vagaRepository.findByEmpresaSlug(empresaSlug).stream()
                .filter(v -> !v.id().equals(idAtual))
                .anyMatch(v -> semAcento(v.titulo()).equals(tituloChave));
        if (existe) {
            throw new VagaDuplicadaException(titulo, empresaSlug);
        }
    }

    /**
     * Os dados da entrada já validados e normalizados.
     */
    private record Dados(String titulo, String descricao, String area, String senioridade,
                         String local, boolean aceitaIniciante, String empresaSlug,
                         Set<Tecnologia> tecnologias) {
    }
}
