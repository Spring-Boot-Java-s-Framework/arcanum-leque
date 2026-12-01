package br.com.arcanumleque.empresa.repositorio;

import br.com.arcanumleque.empresa.modelo.Empresa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * DUBLÊ TEMPORÁRIO do repositório da #21: só o que a Vaga precisa, achar a
 * empresa pelo slug. Sai junto com o dublê da {@link Empresa}.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    /**
     * A empresa com esse slug, se existir.
     */
    Optional<Empresa> findBySlug(String slug);
}
