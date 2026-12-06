package br.com.aluguel.model;

/**
 * Situação de um contrato de crédito ao longo do pagamento.
 */
public enum SituacaoCredito {
    ATIVO("Ativo"),
    QUITADO("Quitado"),
    INADIMPLENTE("Inadimplente");

    private final String descricao;

    SituacaoCredito(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
