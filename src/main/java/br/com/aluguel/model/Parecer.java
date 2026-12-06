package br.com.aluguel.model;

/**
 * Resultado da análise financeira de um pedido.
 */
public enum Parecer {
    APROVADO("Aprovado", StatusPedido.APROVADO),
    REPROVADO("Reprovado", StatusPedido.REPROVADO);

    private final String descricao;
    private final StatusPedido statusResultante;

    Parecer(String descricao, StatusPedido statusResultante) {
        this.descricao = descricao;
        this.statusResultante = statusResultante;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Status que o pedido assume após receber este parecer. */
    public StatusPedido getStatusResultante() {
        return statusResultante;
    }
}
