package br.edu.poo.m0041.model;

import java.math.BigDecimal;

/** Mensalidade presencial = valor base + taxa de material. */
public class TurmaPresencial extends Turma {
    private static final long serialVersionUID = 1L;
    public static final String TIPO = "PRESENCIAL";

    private String sala;
    private BigDecimal taxaMaterial;

    public TurmaPresencial(String nome, String idioma, String nivel, int capacidade,
                           BigDecimal valorBase, int professorId, String sala, BigDecimal taxaMaterial) {
        super(nome, idioma, nivel, capacidade, valorBase, professorId);
        this.sala = sala;
        this.taxaMaterial = taxaMaterial == null ? BigDecimal.ZERO : taxaMaterial;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public String detalhes() {
        return "Presencial, sala " + sala;
    }

    @Override
    public BigDecimal calcularMensalidade() {
        return getValorBase().add(taxaMaterial);
    }

    public String getSala() { return sala; }
    public void setSala(String sala) { this.sala = sala; }
    public BigDecimal getTaxaMaterial() { return taxaMaterial; }
    public void setTaxaMaterial(BigDecimal taxaMaterial) { this.taxaMaterial = taxaMaterial; }
}
