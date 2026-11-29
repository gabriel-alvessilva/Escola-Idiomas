package br.edu.poo.m0041.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Leitor simples de arquivo .env (chave=valor). Lê o .env; se não existir, usa o .env.example. */
public final class Env {

    private static final Map<String, String> VALORES = new HashMap<>();

    private Env() {
    }

    /** Carrega o arquivo e devolve o nome do arquivo usado. */
    public static String carregar() throws IOException {
        Path principal = Path.of(".env");
        Path exemplo = Path.of(".env.example");
        Path usado;
        if (Files.exists(principal)) {
            usado = principal;
        } else if (Files.exists(exemplo)) {
            usado = exemplo;
        } else {
            throw new IOException("Arquivo .env não encontrado. Copie o .env.example para .env na raiz do projeto.");
        }
        lerArquivo(usado);
        return usado.toString();
    }

    private static void lerArquivo(Path arquivo) throws IOException {
        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (String linha : linhas) {
            String l = linha.replace("\uFEFF", "").trim();
            if (l.isEmpty() || l.startsWith("#")) {
                continue;
            }
            int igual = l.indexOf('=');
            if (igual <= 0) {
                continue;
            }
            String chave = l.substring(0, igual).trim();
            String valor = l.substring(igual + 1).trim();
            boolean aspas = valor.length() >= 2
                    && ((valor.startsWith("\"") && valor.endsWith("\""))
                    || (valor.startsWith("'") && valor.endsWith("'")));
            if (aspas) {
                valor = valor.substring(1, valor.length() - 1);
            }
            VALORES.put(chave, valor);
        }
    }

    public static String get(String chave) {
        String valor = VALORES.get(chave);
        if (valor == null) {
            valor = System.getenv(chave);
        }
        if (valor == null) {
            throw new IllegalStateException("Variável '" + chave + "' não definida no .env");
        }
        return valor;
    }

    public static String get(String chave, String padrao) {
        String valor = VALORES.get(chave);
        return valor != null ? valor : padrao;
    }
}
