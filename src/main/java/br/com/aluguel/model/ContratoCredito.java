package br.com.aluguel.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Contrato de crédito opcional associado a um pedido aprovado e concedido por um banco.
 * Fica em coleção própria por ser opcional e ter ciclo de vida independente do pedido
 * (a situação muda conforme os pagamentos).
 */
@Document(collection = "contratos")
public class ContratoCredito {

    @Id
    private String id;

    /** Um pedido possui no máximo um contrato. */
    @Indexed(unique = true)
    private String pedidoId;

    @Indexed
    private String bancoId;
    private String bancoNome;
    private String clienteNome;
    private String automovelDescricao;

    private BigDecimal valorFinanciado;
    private int prazoMeses;
    /** Taxa de juros ao mês, em percentual (ex.: 1.5 = 1,5% a.m.). */
    private BigDecimal taxaJurosMensal;
    private SituacaoCredito situacao;
    private LocalDateTime dataConcessao;

    /**
     * Valor da parcela pela Tabela Price: PMT = PV * i / (1 - (1 + i)^-n).
     * Com taxa zero, a parcela é simplesmente o valor dividido pelo prazo.
     */
    public BigDecimal getValorParcela() {
        BigDecimal n = BigDecimal.valueOf(prazoMeses);
        if (taxaJurosMensal.signum() == 0) {
            return valorFinanciado.divide(n, 2, RoundingMode.HALF_UP);
        }
        MathContext mc = MathContext.DECIMAL64;
        BigDecimal i = taxaJurosMensal.divide(BigDecimal.valueOf(100), mc);
        BigDecimal fator = BigDecimal.ONE.add(i).pow(prazoMeses, mc);
        BigDecimal parcela = valorFinanciado.multiply(i.multiply(fator, mc), mc)
                .divide(fator.subtract(BigDecimal.ONE), mc);
        return parcela.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getValorTotalPago() {
        return getValorParcela().multiply(BigDecimal.valueOf(prazoMeses));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPedidoId() { return pedidoId; }
    public void setPedidoId(String pedidoId) { this.pedidoId = pedidoId; }
    public String getBancoId() { return bancoId; }
    public void setBancoId(String bancoId) { this.bancoId = bancoId; }
    public String getBancoNome() { return bancoNome; }
    public void setBancoNome(String bancoNome) { this.bancoNome = bancoNome; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getAutomovelDescricao() { return automovelDescricao; }
    public void setAutomovelDescricao(String automovelDescricao) { this.automovelDescricao = automovelDescricao; }
    public BigDecimal getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(BigDecimal valorFinanciado) { this.valorFinanciado = valorFinanciado; }
    public int getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(int prazoMeses) { this.prazoMeses = prazoMeses; }
    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) { this.taxaJurosMensal = taxaJurosMensal; }
    public SituacaoCredito getSituacao() { return situacao; }
    public void setSituacao(SituacaoCredito situacao) { this.situacao = situacao; }
    public LocalDateTime getDataConcessao() { return dataConcessao; }
    public void setDataConcessao(LocalDateTime dataConcessao) { this.dataConcessao = dataConcessao; }
}
