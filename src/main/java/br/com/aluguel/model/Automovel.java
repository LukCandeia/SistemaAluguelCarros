package br.com.aluguel.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

/**
 * Automóvel disponível para aluguel. Pode pertencer a um cliente, a uma empresa ou a um banco.
 */
@Document(collection = "automoveis")
public class Automovel {

    public static final int ANO_MINIMO = 1950;

    @Id
    private String id;

    @NotBlank(message = "Informe a marca")
    private String marca;

    @NotBlank(message = "Informe o modelo")
    private String modelo;

    @NotNull(message = "Informe o ano")
    @Min(value = ANO_MINIMO, message = "Ano inválido")
    private Integer ano;

    /** Placa no padrão antigo (ABC1234) ou Mercosul (ABC1D23), armazenada sem hífen. */
    @NotBlank(message = "Informe a placa")
    @Pattern(regexp = "(?i)[A-Z]{3}-?\\d[A-Z0-9]\\d{2}", message = "Placa inválida")
    @Indexed(unique = true)
    private String placa;

    /** Identificador do veículo (matrícula / RENAVAM). */
    @NotBlank(message = "Informe a matrícula")
    @Indexed(unique = true)
    private String matricula;

    @NotNull(message = "Informe o valor da diária")
    @DecimalMin(value = "0.01", message = "O valor da diária deve ser maior que zero")
    private BigDecimal valorDiaria;

    private Proprietario proprietario;

    private boolean disponivelParaAluguel = true;

    public String getDescricao() {
        return marca + " " + modelo + " " + ano;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(BigDecimal valorDiaria) { this.valorDiaria = valorDiaria; }
    public Proprietario getProprietario() { return proprietario; }
    public void setProprietario(Proprietario proprietario) { this.proprietario = proprietario; }
    public boolean isDisponivelParaAluguel() { return disponivelParaAluguel; }
    public void setDisponivelParaAluguel(boolean disponivelParaAluguel) { this.disponivelParaAluguel = disponivelParaAluguel; }
}
