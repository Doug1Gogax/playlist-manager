
package com.playlist.playlist.manager.util;

import java.text.Normalizer;
import java.util.Locale;

public final class NormalizadorTexto {

    private NormalizadorTexto() {
    }

    public static String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        return Normalizer
                .normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .strip()
                .replaceAll("\\s+", " ");

    }
}
