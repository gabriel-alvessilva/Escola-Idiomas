package br.edu.poo.m0041.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Mensalidade online = valor base com 10% de desconto (sem custo de sala). */
public class TurmaOnline extends Turma {
    private static final long serialVersionUID = 1L;
    public static final String TIPO = "ONLINE";
    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.90");

    private String plataforma;
    private String linkAula;

    public TurmaOnline(String nome, String idioma, String nivel, int capacidade,
                       BigDecimal valorBase, int professorId, String plataforma, String linkAula) {
        super(nome, idioma, nivel, capacidade, valorBase, professorId);
        this.plataforma = plataforma;
        this.linkAula = linkAula;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public String detalhes() {
        return "Online, " + plataforma + " (" + linkAula + ")";
    }

    @Override
    public BigDecimal calcularMensalidade() {
        return getValorBase().multiply(FATOR_DESCONTO).setScale(2, RoundingMode.HALF_UP);
    }

    public String getPlataforma() { return plataforma; }
    public void setPlataforma(String plataforma) { this.plataforma = plataforma; }
    public String getLinkAula() { return linkAula; }
    public void setLinkAula(String linkAula) { this.linkAula = linkAula; }
}
