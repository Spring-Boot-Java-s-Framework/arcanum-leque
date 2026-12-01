package br.com.arcanumleque.vaga.repositorio;

import br.com.arcanumleque.vaga.modelo.Tecnologia;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Acesso ao catálogo de tecnologias (tabela {@code tecnologia}). O
 * {@code JpaRepository} já traz o {@code findAll} que o serviço usa.
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {
}
