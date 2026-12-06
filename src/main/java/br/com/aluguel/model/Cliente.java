package br.com.aluguel.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "clientes")
public class Cliente {

    public static final int MAX_EMPREGOS = 3;

    @Id
    private String id;

    @NotBlank(message = "Informe o nome")
    private String nome;

    @NotBlank(message = "Informe o CPF")
    @CPF(message = "CPF inválido")
    @Indexed(unique = true)
    private String cpf;

    @NotBlank(message = "Informe o RG")
    private String rg;

    @NotBlank(message = "Informe a profissão")
    private String profissao;

    @Valid
    @NotNull
    private Endereco endereco = new Endereco();

    private List<Emprego> empregos = new ArrayList<>();

    public BigDecimal rendaTotal() {
        return empregos.stream()
                .map(Emprego::getRendimento)
                .filter(r -> r != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getRg() { return rg; }
    public void setRg(String rg) { this.rg = rg; }
    public String getProfissao() { return profissao; }
    public void setProfissao(String profissao) { this.profissao = profissao; }
    public Endereco getEndereco() { return endereco; }
    public void setEndereco(Endereco endereco) { this.endereco = endereco; }
    public List<Emprego> getEmpregos() { return empregos; }
    public void setEmpregos(List<Emprego> empregos) { this.empregos = empregos == null ? new ArrayList<>() : empregos; }
}
