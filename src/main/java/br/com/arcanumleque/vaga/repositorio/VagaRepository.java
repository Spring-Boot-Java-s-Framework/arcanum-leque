package br.com.arcanumleque.vaga.repositorio;

import br.com.arcanumleque.vaga.modelo.Vaga;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Acesso à tabela {@code vaga}. O Spring Data gera a implementação: o
 * {@code JpaRepository} já traz {@code findAll(Pageable)}, {@code findById},
 * {@code save} e {@code delete}.
 *
 * @author Carlos Neto
 * @since 2026-10-12
 */
public interface VagaRepository extends JpaRepository<Vaga, Long> {

    /**
     * As vagas de uma empresa; usada para checar título repetido na mesma
     * empresa.
     */
    List<Vaga> findByEmpresaSlug(String empresaSlug);

    /**
     * Quantas candidaturas a vaga tem; usada para recusar a remoção com 409.
     * A consulta cita a entidade {@code Candidatura} só pelo nome, em JPQL,
     * para a frente Vaga não importar classes da frente Pessoa.
     */
    @Query("select count(c) from Candidatura c where c.vaga.id = :vagaId")
    long contarCandidaturas(@Param("vagaId") Long vagaId);
}
