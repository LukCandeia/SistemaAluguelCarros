package br.com.aluguel.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CNPJ;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Agente que representa uma empresa ou um banco. Analisa financeiramente os pedidos
 * de aluguel e pode ser proprietário de automóveis.
 */
@Document(collection = "agentes")
public class Agente {

    @Id
    private String id;

    /** Conta de acesso associada; definida no cadastro e nunca alterada pelo formulário. */
    @Indexed(unique = true, sparse = true)
    private String usuarioId;

    @NotBlank(message = "Informe o nome da instituição")
    private String nome;

    @NotBlank(message = "Informe o CNPJ")
    @CNPJ(message = "CNPJ inválido")
    @Indexed(unique = true)
    private String cnpj;

    @NotBlank(message = "Informe o telefone")
    @Pattern(regexp = "[\\d ()+-]{10,20}", message = "Telefone inválido")
    private String telefone;

    @NotNull(message = "Informe o tipo")
    private TipoAgente tipo;

    @Valid
    @NotNull
    private Endereco endereco = new Endereco();

    public boolean isBanco() {
        return tipo == TipoAgente.BANCO;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public TipoAgente getTipo() { return tipo; }
    public void setTipo(TipoAgente tipo) { this.tipo = tipo; }
    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
}
