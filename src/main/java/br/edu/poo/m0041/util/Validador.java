package br.edu.poo.m0041.util;

import br.edu.poo.m0041.exception.ValidacaoException;

/** Cada método valida o texto digitado e devolve o valor já limpo, ou lança ValidacaoException. */
public final class Validador {
    private Validador() {
    }

    public static String obrigatorio(String v) throws ValidacaoException {
        if (v == null || v.isBlank()) throw new ValidacaoException("Campo obrigatório.");
        if (v.length() > 100) throw new ValidacaoException("Máximo de 100 caracteres.");
        return v.trim();
    }

    public static String texto(String v) throws ValidacaoException {
        if (v == null || v.trim().length() < 3) throw new ValidacaoException("Digite ao menos 3 caracteres.");
        if (v.trim().length() > 80) throw new ValidacaoException("Máximo de 80 caracteres.");
        return v.trim();
    }

    public static String nome(String v) throws ValidacaoException {
        if (v == null || v.trim().length() < 3) throw new ValidacaoException("O nome deve ter ao menos 3 caracteres.");
        if (v.trim().length() > 100) throw new ValidacaoException("O nome deve ter no máximo 100 caracteres.");
        if (!v.trim().matches("[\\p{L} .'-]+")) throw new ValidacaoException("O nome deve conter apenas letras e espaços.");
        return v.trim();
    }

    /** Aceita qualquer CPF com 11 dígitos (não confere os dígitos verificadores). */
    public static String cpf(String v) throws ValidacaoException {
        String d = v == null ? "" : v.replaceAll("\\D", "");
        if (d.length() != 11) throw new ValidacaoException("O CPF deve ter 11 dígitos.");
        return d;
    }

    public static String email(String v) throws ValidacaoException {
        if (v == null || v.isBlank()) throw new ValidacaoException("O e-mail é obrigatório.");
        String e = v.trim();
        if (e.length() > 120 || !e.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new ValidacaoException("E-mail inválido (exemplo: nome@dominio.com).");
        }
        return e.toLowerCase();
    }

    public static String telefone(String v) throws ValidacaoException {
        String d = v == null ? "" : v.replaceAll("\\D", "");
        if (d.length() != 10 && d.length() != 11) throw new ValidacaoException("Telefone deve ter DDD + 8 ou 9 dígitos.");
        if (d.charAt(0) == '0') throw new ValidacaoException("DDD inválido.");
        return d;
    }

    public static String cep(String v) throws ValidacaoException {
        String d = v == null ? "" : v.replaceAll("\\D", "");
        if (d.length() != 8) throw new ValidacaoException("O CEP deve ter 8 dígitos.");
        return d;
    }

    public static String uf(String v) throws ValidacaoException {
        if (v == null || !v.trim().matches("[A-Za-z]{2}")) throw new ValidacaoException("UF deve ter 2 letras (ex.: PE).");
        return v.trim().toUpperCase();
    }

    public static String url(String v) throws ValidacaoException {
        if (v == null || !v.trim().matches("^https?://\\S+$") || v.trim().length() > 200) {
            throw new ValidacaoException("Link inválido (deve começar com http:// ou https://).");
        }
        return v.trim();
    }
}
