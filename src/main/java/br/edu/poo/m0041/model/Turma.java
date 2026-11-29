package br.edu.poo.m0041.model;

import br.edu.poo.m0041.util.Formatador;

import java.io.Serializable;
import java.math.BigDecimal;

/** Classe ABSTRATA com métodos abstratos: a mensalidade depende do tipo de turma (POLIMORFISMO). */
public abstract class Turma implements Serializable, Exportavel {
    private static final long serialVersionUID = 1L;

    private int id;
    private String nome;
    private String idioma;
    private String nivel;
    private int capacidade;
    private BigDecimal valorBase;
    private int professorId;
    private String professorNome; // preenchido pelo JOIN na consulta

    protected Turma(String nome, String idioma, String nivel, int capacidade,
                    BigDecimal valorBase, int professorId) {
        this.nome = nome;
        this.idioma = idioma;
        this.nivel = nivel;
        this.capacidade = capacidade;
        this.valorBase = valorBase;
        this.professorId = professorId;
    }

    public abstract String getTipo();

    public abstract String detalhes();

    public abstract BigDecimal calcularMensalidade();

    @Override
    public String paraTexto() {
        return String.format("[%d] %s (%s - %s) | %s | Vagas: %d | Professor: %s (ID %d) | Mensalidade: %s",
                id, nome, idioma, nivel, detalhes(), capacidade,
                professorNome == null ? "-" : professorNome, professorId,
                Formatador.dinheiro(calcularMensalidade()));
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getIdioma() { return idioma; }
    public void setIdioma(String idioma) { this.idioma = idioma; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }
    public BigDecimal getValorBase() { return valorBase; }
    public void setValorBase(BigDecimal valorBase) { this.valorBase = valorBase; }
    public int getProfessorId() { return professorId; }
    public void setProfessorId(int professorId) { this.professorId = professorId; }
    public String getProfessorNome() { return professorNome; }
    public void setProfessorNome(String professorNome) { this.professorNome = professorNome; }
}
