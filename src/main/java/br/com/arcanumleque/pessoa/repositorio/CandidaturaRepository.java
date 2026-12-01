package br.com.arcanumleque.pessoa.repositorio;

package br.com.arcanumleque.pessoa.repositorio;

import br.com.arcanumleque.pessoa.modelo.Candidatura;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Acesso à tabela {@code candidatura}.
 *
 * @author Rosane Neckel
 * @since 2026-12-01
 */
public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    @EntityGraph(attributePaths = {"vaga"})
    List<Candidatura> findByPessoaIdOrderByCriadaEm(Long pessoaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    boolean existsByPessoaIdAndVagaId(Long pessoaId, Long vagaId);


    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasDaPessoa(@Param("pessoaId") Long pessoaId);
}