package br.com.arcanumleque.comum.modelo;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Grava a {@link Senioridade} pelo rótulo ("Júnior") numa coluna de texto. É
 * o formato que a tabela {@code vaga} e a carga {@code dados/vagas.sql} já
 * usam. Só vale onde a entidade pede com {@code @Convert}: a Pessoa continua
 * gravando o nome da constante.
 *
 * @author Carlos Neto
 * @since 2026-12-01
 */
@Converter
public class SenioridadeConverter implements AttributeConverter<Senioridade, String> {

    /**
     * Senioridade → texto da coluna.
     */
    @Override
    public String convertToDatabaseColumn(Senioridade senioridade) {
        return senioridade == null ? null : senioridade.rotulo();
    }

    /**
     * Texto da coluna → senioridade, aceitando qualquer grafia.
     *
     * @throws IllegalStateException se a coluna tiver um texto que não é senioridade
     */
    @Override
    public Senioridade convertToEntityAttribute(String texto) {
        if (texto == null) {
            return null;
        }
        return Senioridade.talvez(texto).orElseThrow(() ->
                new IllegalStateException("Senioridade desconhecida no banco: " + texto));
    }
}
