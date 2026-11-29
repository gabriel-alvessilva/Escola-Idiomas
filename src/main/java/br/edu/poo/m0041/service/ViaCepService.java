package br.edu.poo.m0041.service;

import br.edu.poo.m0041.exception.CepInvalidoException;
import br.edu.poo.m0041.model.Endereco;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Consome a API pública ViaCEP (https://viacep.com.br) para preencher o endereço a partir do CEP. */
public class ViaCepService {

    private static final String URL_BASE = "https://viacep.com.br/ws/";

    private final HttpClient cliente = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public Endereco buscar(String cep) throws CepInvalidoException, IOException, InterruptedException {
        if (cep == null || !cep.matches("\\d{8}")) {
            throw new CepInvalidoException("O CEP deve ter 8 dígitos.");
        }
        HttpRequest requisicao = HttpRequest.newBuilder(URI.create(URL_BASE + cep + "/json/"))
                .timeout(Duration.ofSeconds(4))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> resposta = cliente.send(requisicao,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        if (resposta.statusCode() == 400) {
            throw new CepInvalidoException("CEP em formato inválido.");
        }
        if (resposta.statusCode() != 200) {
            throw new IOException("ViaCEP respondeu com status " + resposta.statusCode());
        }
        return converter(resposta.body(), cep);
    }

    /** Transforma o JSON da ViaCEP em Endereco (sem bibliotecas externas). */
    public Endereco converter(String json, String cep) throws CepInvalidoException {
        if (json.contains("\"erro\"")) {
            throw new CepInvalidoException("CEP não encontrado.");
        }
        Endereco e = new Endereco();
        e.setCep(cep);
        e.setLogradouro(extrair(json, "logradouro"));
        e.setBairro(extrair(json, "bairro"));
        e.setCidade(extrair(json, "localidade"));
        e.setUf(extrair(json, "uf"));
        return e;
    }

    private String extrair(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? desescapar(m.group(1)).trim() : "";
    }

    private String desescapar(String texto) {
        Matcher m = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(texto);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(String.valueOf((char) Integer.parseInt(m.group(1), 16))));
        }
        m.appendTail(sb);
        return sb.toString().replace("\\\"", "\"").replace("\\/", "/");
    }
}
