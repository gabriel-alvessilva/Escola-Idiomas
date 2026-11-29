package br.edu.poo.m0041.util;

import br.edu.poo.m0041.exception.ValidacaoException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

/**
 * Leitura segura do teclado. TUDO é lido com nextLine() e convertido depois,
 * evitando o bug clássico de misturar nextInt() com nextLine().
 */
public final class Entrada {
    private static final Scanner SC = new Scanner(System.in);

    @FunctionalInterface
    public interface Validacao {
        String aplicar(String valor) throws ValidacaoException;
    }

    private Entrada() {
    }

    public static String lerLinha(String rotulo) {
        System.out.print(rotulo + ": ");
        return SC.nextLine().trim();
    }

    public static String lerCampo(String rotulo, Validacao validacao) {
        while (true) {
            String s = lerLinha(rotulo);
            try {
                return validacao.aplicar(s);
            } catch (ValidacaoException e) {
                System.out.println("  [ERRO] " + e.getMessage());
            }
        }
    }

    public static String lerCampoOuManter(String rotulo, String atual, Validacao validacao) {
        while (true) {
            String s = lerLinha(rotulo + " [" + atual + "] (Enter mantém)");
            if (s.isEmpty()) return atual;
            try {
                return validacao.aplicar(s);
            } catch (ValidacaoException e) {
                System.out.println("  [ERRO] " + e.getMessage());
            }
        }
    }

    public static int lerInt(String rotulo, int min, int max) {
        while (true) {
            String s = lerLinha(rotulo);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
                System.out.println("  [ERRO] Digite um número entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [ERRO] Digite um número inteiro válido.");
            }
        }
    }

    public static int lerIntOuManter(String rotulo, int atual, int min, int max) {
        while (true) {
            String s = lerLinha(rotulo + " [" + atual + "] (Enter mantém)");
            if (s.isEmpty()) return atual;
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
                System.out.println("  [ERRO] Digite um número entre " + min + " e " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [ERRO] Digite um número inteiro válido.");
            }
        }
    }

    public static BigDecimal lerDecimal(String rotulo, double min, double max) {
        while (true) {
            String s = lerLinha(rotulo);
            BigDecimal v = converter(s, min, max);
            if (v != null) return v;
        }
    }

    public static BigDecimal lerDecimalOuManter(String rotulo, BigDecimal atual, double min, double max) {
        while (true) {
            String s = lerLinha(rotulo + " [" + atual + "] (Enter mantém)");
            if (s.isEmpty()) return atual;
            BigDecimal v = converter(s, min, max);
            if (v != null) return v;
        }
    }

    private static BigDecimal converter(String s, double min, double max) {
        try {
            BigDecimal v = new BigDecimal(s.replace(',', '.')).setScale(2, RoundingMode.HALF_UP);
            if (v.doubleValue() < min || v.doubleValue() > max) {
                System.out.println("  [ERRO] Digite um valor entre " + min + " e " + max + ".");
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            System.out.println("  [ERRO] Valor inválido (exemplo: 250,00).");
            return null;
        }
    }

    public static String lerOpcao(String rotulo, String[] opcoes) {
        System.out.println(rotulo + ":");
        for (int i = 0; i < opcoes.length; i++) {
            System.out.println("  " + (i + 1) + " - " + opcoes[i]);
        }
        return opcoes[lerInt("Opção", 1, opcoes.length) - 1];
    }

    public static String lerOpcaoOuManter(String rotulo, String[] opcoes, String atual) {
        System.out.println(rotulo + " (atual: " + atual + "):");
        for (int i = 0; i < opcoes.length; i++) {
            System.out.println("  " + (i + 1) + " - " + opcoes[i]);
        }
        while (true) {
            String s = lerLinha("Opção (Enter mantém)");
            if (s.isEmpty()) return atual;
            try {
                int n = Integer.parseInt(s);
                if (n >= 1 && n <= opcoes.length) return opcoes[n - 1];
            } catch (NumberFormatException ignorada) {
                // cai na mensagem de erro abaixo
            }
            System.out.println("  [ERRO] Escolha um número entre 1 e " + opcoes.length + ".");
        }
    }

    public static boolean confirmar(String mensagem) {
        while (true) {
            String s = lerLinha(mensagem + " (s/n)").toLowerCase();
            if (s.equals("s") || s.equals("sim")) return true;
            if (s.equals("n") || s.equals("nao") || s.equals("não")) return false;
            System.out.println("  [ERRO] Responda com s ou n.");
        }
    }
}
