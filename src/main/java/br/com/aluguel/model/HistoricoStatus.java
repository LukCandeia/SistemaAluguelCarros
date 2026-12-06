package br.com.aluguel.model;

import java.time.LocalDateTime;

/**
 * Registro de uma mudança de status do pedido: qual status, quando e por quem.
 */
public class HistoricoStatus {

    private StatusPedido status;
    private LocalDateTime dataAlteracao;
    private String alteradoPor;

    public HistoricoStatus() {
    }

    public HistoricoStatus(StatusPedido status, LocalDateTime dataAlteracao, String alteradoPor) {
        this.status = status;
        this.dataAlteracao = dataAlteracao;
        this.alteradoPor = alteradoPor;
    }

    public StatusPedido getStatus() { return status; }
    public void setStatus(StatusPedido status) { this.status = status; }
    public LocalDateTime getDataAlteracao() { return dataAlteracao; }
    public void setDataAlteracao(LocalDateTime dataAlteracao) { this.dataAlteracao = dataAlteracao; }
    public String getAlteradoPor() { return alteradoPor; }
    public void setAlteradoPor(String alteradoPor) { this.alteradoPor = alteradoPor; }
}
