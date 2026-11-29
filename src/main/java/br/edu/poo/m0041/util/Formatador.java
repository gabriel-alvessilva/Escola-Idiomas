package br.edu.poo.m0041.util;

import java.math.BigDecimal;
import java.util.Locale;

public final class Formatador {
    private Formatador() {
    }

    public static String cpf(String d) {
        if (d == null || d.length() != 11) return d;
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static String telefone(String d) {
        if (d == null) return "";
        if (d.length() == 11) return "(" + d.substring(0, 2) + ") " + d.substring(2, 7) + "-" + d.substring(7);
        if (d.length() == 10) return "(" + d.substring(0, 2) + ") " + d.substring(2, 6) + "-" + d.substring(6);
        return d;
    }

    public static String cep(String d) {
        if (d == null || d.length() != 8) return d;
        return d.substring(0, 5) + "-" + d.substring(5);
    }

    public static String dinheiro(BigDecimal v) {
        return "R$ " + String.format(Locale.of("pt", "BR"), "%,.2f", v);
    }
}
