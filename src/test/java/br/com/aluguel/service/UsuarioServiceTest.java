package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService service;

    @Test
    void criaUsuarioComEmailNormalizadoESenhaCriptografada() {
        when(repository.existsByEmail("maria@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hash");
        when(repository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario usuario = service.criar("  Maria@Email.com ", "senha123", Perfil.CLIENTE);

        assertThat(usuario.getEmail()).isEqualTo("maria@email.com");
        assertThat(usuario.getSenhaHash()).isEqualTo("hash");
        assertThat(usuario.getPerfil()).isEqualTo(Perfil.CLIENTE);
    }

    @Test
    void rejeitaEmailJaCadastrado() {
        when(repository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThatThrownBy(() -> service.criar("maria@email.com", "senha123", Perfil.CLIENTE))
                .isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).save(any());
    }
}
