package br.com.aluguel.security;

import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Usuário autenticado na sessão. Expõe o id e o perfil para as verificações de
 * propriedade feitas nos controllers.
 */
public class UsuarioAutenticado implements UserDetails {

    private final String id;
    private final String email;
    private final String senhaHash;
    private final Perfil perfil;

    public UsuarioAutenticado(Usuario usuario) {
        this.id = usuario.getId();
        this.email = usuario.getEmail();
        this.senhaHash = usuario.getSenhaHash();
        this.perfil = usuario.getPerfil();
    }

    public String getId() { return id; }
    public Perfil getPerfil() { return perfil; }
    public boolean isCliente() { return perfil == Perfil.CLIENTE; }
    public boolean isAgente() { return perfil == Perfil.AGENTE; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    @Override
    public String getPassword() { return senhaHash; }

    @Override
    public String getUsername() { return email; }
}
