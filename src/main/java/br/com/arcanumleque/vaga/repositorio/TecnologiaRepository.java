package br.com.arcanumleque.vaga.repositorio;

import br.com.arcanumleque.vaga.modelo.Tecnologia;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Acesso ao catálogo de tecnologias (tabela {@code tecnologia}).
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {

    /**
     * As tecnologias do catálogo cujo nome está na lista.
     */
    List<Tecnologia> findByNomeIn(Collection<String> nomes);
}
