package br.edu.poo.m0041.model;

import br.edu.poo.m0041.util.Formatador;

/** HERANÇA: Professor é uma Pessoa. Também implementa a interface Exportavel. */
public class Professor extends Pessoa implements Exportavel {
    private static final long serialVersionUID = 1L;

    private String idiomaPrincipal;
    private Endereco endereco;

    public Professor() {
    }

    public Professor(String nome, String cpf, String email, String telefone,
                     String idiomaPrincipal, Endereco endereco) {
        super(nome, cpf, email, telefone);
        this.idiomaPrincipal = idiomaPrincipal;
        this.endereco = endereco;
    }

    @Override
    public String getPapel() {
        return "Professor";
    }

    public String getIdiomaPrincipal() { return idiomaPrincipal; }
    public void setIdiomaPrincipal(String idiomaPrincipal) { this.idiomaPrincipal = idiomaPrincipal; }
    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }

    @Override
    public String paraTexto() {
        return String.format("[%d] %s | CPF %s | %s | Tel %s | Idioma: %s%n      Endereço: %s",
                getId(), getNome(), Formatador.cpf(getCpf()), getEmail(),
                Formatador.telefone(getTelefone()), idiomaPrincipal, endereco);
    }
}
