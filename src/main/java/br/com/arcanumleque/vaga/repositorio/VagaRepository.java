package br.com.arcanumleque.vaga.repositorio;

import br.com.arcanumleque.empresa.modelo.Empresa;
import br.com.arcanumleque.vaga.modelo.Vaga;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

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
     * Uma página de vagas já com a empresa de cada uma, na mesma consulta
     * (sem uma consulta extra por empresa ao montar a resposta).
     */
    @Override
    @EntityGraph(attributePaths = "empresa")
    Page<Vaga> findAll(Pageable pageable);

    /**
     * Todas as vagas já com a empresa de cada uma, na mesma consulta.
     */
    @Override
    @EntityGraph(attributePaths = "empresa")
    List<Vaga> findAll();

    /**
     * As vagas de uma empresa; usada para checar título repetido na mesma
     * empresa.
     */
    List<Vaga> findByEmpresa(Empresa empresa);
}
