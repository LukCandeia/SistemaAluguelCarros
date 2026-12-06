package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Criação e remoção das contas de acesso. A senha é sempre armazenada como hash.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Verifica se o e-mail pode ser usado em uma nova conta, sem gravar nada.
     * Permite validar todos os dados de um cadastro antes de persistir qualquer documento.
     */
    public void validarEmailDisponivel(String email) {
        if (repository.existsByEmail(normalizar(email))) {
            throw new RegraNegocioException("Já existe uma conta com este e-mail");
        }
    }

    public Usuario criar(String email, String senha, Perfil perfil) {
        validarEmailDisponivel(email);
        return repository.save(new Usuario(normalizar(email), passwordEncoder.encode(senha), perfil));
    }

    public void excluir(String usuarioId) {
        repository.deleteById(usuarioId);
    }

    static String normalizar(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }
}
