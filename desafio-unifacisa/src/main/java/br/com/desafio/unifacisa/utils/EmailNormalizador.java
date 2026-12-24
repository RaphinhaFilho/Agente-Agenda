package br.com.desafio.unifacisa.utils;

import java.util.Locale;

public final class EmailNormalizador {

    private EmailNormalizador() {
    }

    public static String normalizar(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
