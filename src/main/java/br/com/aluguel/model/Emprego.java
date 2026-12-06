package br.com.aluguel.model;

import java.math.BigDecimal;

public class Emprego {

    private String entidadeEmpregadora;
    private BigDecimal rendimento;

    public Emprego() {
    }

    public Emprego(String entidadeEmpregadora, BigDecimal rendimento) {
        this.entidadeEmpregadora = entidadeEmpregadora;
        this.rendimento = rendimento;
    }

    public boolean isVazio() {
        return (entidadeEmpregadora == null || entidadeEmpregadora.isBlank()) && rendimento == null;
    }

    public String getEntidadeEmpregadora() { return entidadeEmpregadora; }
    public void setEntidadeEmpregadora(String entidadeEmpregadora) { this.entidadeEmpregadora = entidadeEmpregadora; }
    public BigDecimal getRendimento() { return rendimento; }
    public void setRendimento(BigDecimal rendimento) { this.rendimento = rendimento; }
}
