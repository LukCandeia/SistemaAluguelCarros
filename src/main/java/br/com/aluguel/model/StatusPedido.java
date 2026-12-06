package br.com.aluguel.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Ciclo de vida de um pedido de aluguel. As transições permitidas ficam centralizadas
 * aqui, para que nenhuma parte do sistema leve um pedido a um estado inválido
 * (por exemplo, aprovar um pedido cancelado).
 *
 * <pre>
 * EM_ANALISE -> APROVADO | REPROVADO | CANCELADO
 * APROVADO   -> CONTRATO_EM_EXECUCAO | CANCELADO
 * REPROVADO, CANCELADO e CONTRATO_EM_EXECUCAO são finais.
 * </pre>
 */
public enum StatusPedido {
    EM_ANALISE("Em análise"),
    APROVADO("Aprovado"),
    REPROVADO("Reprovado"),
    CANCELADO("Cancelado"),
    CONTRATO_EM_EXECUCAO("Contrato em execução");

    /** Status que ocupam o automóvel no período do pedido. */
    public static final Set<StatusPedido> ATIVOS = EnumSet.of(EM_ANALISE, APROVADO, CONTRATO_EM_EXECUCAO);

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean podeTransitarPara(StatusPedido destino) {
        return switch (this) {
            case EM_ANALISE -> destino == APROVADO || destino == REPROVADO || destino == CANCELADO;
            case APROVADO -> destino == CONTRATO_EM_EXECUCAO || destino == CANCELADO;
            case REPROVADO, CANCELADO, CONTRATO_EM_EXECUCAO -> false;
        };
    }

    public boolean isAtivo() {
        return ATIVOS.contains(this);
    }
}
