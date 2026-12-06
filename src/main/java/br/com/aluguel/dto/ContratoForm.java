package br.com.aluguel.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Condições do contrato de crédito informadas pelo banco.
 */
public class ContratoForm {

    @NotBlank
    private String pedidoId;

    @NotNull(message = "Informe o valor financiado")
    @DecimalMin(value = "0.01", message = "O valor financiado deve ser maior que zero")
    private BigDecimal valorFinanciado;

    @NotNull(message = "Informe o prazo")
    @Min(value = 1, message = "O prazo mínimo é de 1 mês")
    @Max(value = 60, message = "O prazo máximo é de 60 meses")
    private Integer prazoMeses;

    @NotNull(message = "Informe a taxa de juros")
    @DecimalMin(value = "0", message = "A taxa não pode ser negativa")
    @DecimalMax(value = "20", message = "A taxa máxima é de 20% ao mês")
    private BigDecimal taxaJurosMensal;

    public String getPedidoId() { return pedidoId; }
    public void setPedidoId(String pedidoId) { this.pedidoId = pedidoId; }
    public BigDecimal getValorFinanciado() { return valorFinanciado; }
    public void setValorFinanciado(BigDecimal valorFinanciado) { this.valorFinanciado = valorFinanciado; }
    public Integer getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(Integer prazoMeses) { this.prazoMeses = prazoMeses; }
    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) { this.taxaJurosMensal = taxaJurosMensal; }
}
