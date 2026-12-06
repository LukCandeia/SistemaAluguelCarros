package br.com.aluguel.model;

/**
 * Tipo de instituição representada pelo agente. Apenas bancos concedem contratos de crédito.
 */
public enum TipoAgente {
    EMPRESA("Empresa"),
    BANCO("Banco");

    private final String descricao;

    TipoAgente(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
