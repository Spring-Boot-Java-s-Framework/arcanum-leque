package br.com.arcanumleque.comum.texto;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Funções de texto usadas por mais de uma frente.
 *
 * Classe utilitária: só métodos estáticos, sem estado. Por isso não é um bean
 * do Spring e tem construtor privado (ninguém precisa de uma instância).
 *
 * @author Carlos Neto
 * @since 2026-11-30
 */
public final class Textos {

    /**
     * Impede instâncias: a classe só tem métodos estáticos.
     */
    private Textos() {
    }

    /**
     * Minúsculas, sem acento e sem espaços nas pontas: serve de chave de
     * comparação ("Júnior", "junior" e " JUNIOR " viram "junior").
     * {@code null} vira texto vazio.
     */
    public static String semAcento(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
