package br.com.arcanumleque.vaga.repositorio;

import br.com.arcanumleque.vaga.modelo.Vaga;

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
     * As vagas de uma empresa; usada para checar título repetido na mesma
     * empresa.
     */
    List<Vaga> findByEmpresaSlug(String empresaSlug);
}
