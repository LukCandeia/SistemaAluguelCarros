package br.com.aluguel.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Conta de acesso ao sistema. Cada cliente ou agente possui exatamente um usuário,
 * identificado pelo e-mail.
 */
@Document(collection = "usuarios")
public class Usuario {

    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String senhaHash;

    private Perfil perfil;

    public Usuario() {
    }

    public Usuario(String email, String senhaHash, Perfil perfil) {
        this.email = email;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String senhaHash) { this.senhaHash = senhaHash; }
    public Perfil getPerfil() { return perfil; }
    public void setPerfil(Perfil perfil) { this.perfil = perfil; }
}
