package br.com.aluguel.dto;

import br.com.aluguel.model.Agente;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Formulário de autocadastro do agente: dados da instituição mais as credenciais de acesso.
 */
public class CadastroAgenteForm {

    @Valid
    private Agente agente = new Agente();

    @NotBlank(message = "Informe o e-mail")
    @Email(message = "E-mail inválido")
    private String email;

    @NotBlank(message = "Informe a senha")
    @Size(min = 6, message = "A senha deve ter pelo menos 6 caracteres")
    private String senha;

    public Agente getAgente() { return agente; }
    public void setAgente(Agente agente) { this.agente = agente; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
