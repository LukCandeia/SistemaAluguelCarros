package br.com.aluguel.model;

import java.time.LocalDateTime;

/**
 * Avaliação financeira registrada por um agente. Fica embutida no pedido, pois cada
 * pedido recebe no máximo uma avaliação e ela é sempre exibida junto com ele.
 */
public class AvaliacaoFinanceira {

    private String agenteId;
    private String agenteNome;
    private LocalDateTime dataAnalise;
    private Parecer parecer;
    private String observacao;

    public AvaliacaoFinanceira() {
    }

    public AvaliacaoFinanceira(String agenteId, String agenteNome, LocalDateTime dataAnalise,
                               Parecer parecer, String observacao) {
        this.agenteId = agenteId;
        this.agenteNome = agenteNome;
        this.dataAnalise = dataAnalise;
        this.parecer = parecer;
        this.observacao = observacao;
    }

    public String getAgenteId() { return agenteId; }
    public void setAgenteId(String agenteId) { this.agenteId = agenteId; }
    public String getAgenteNome() { return agenteNome; }
    public void setAgenteNome(String agenteNome) { this.agenteNome = agenteNome; }
    public LocalDateTime getDataAnalise() { return dataAnalise; }
    public void setDataAnalise(LocalDateTime dataAnalise) { this.dataAnalise = dataAnalise; }
    public Parecer getParecer() { return parecer; }
    public void setParecer(Parecer parecer) { this.parecer = parecer; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
