package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.TipoAgente;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.repository.AgenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenteServiceTest {

    @Mock
    private AgenteRepository repository;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private AgenteService service;

    private Agente agente;

    @BeforeEach
    void setUp() {
        agente = new Agente();
        agente.setNome("Banco Central de Testes");
        agente.setCnpj("11.222.333/0001-81");
        agente.setTelefone("(31) 3333-4444");
        agente.setTipo(TipoAgente.BANCO);
    }

    @Test
    void cadastraAgenteComPerfilAgenteECnpjNormalizado() {
        Usuario usuario = new Usuario("banco@email.com", "hash", Perfil.AGENTE);
        usuario.setId("u1");
        when(repository.existsByCnpj("11222333000181")).thenReturn(false);
        when(usuarioService.criar("banco@email.com", "senha123", Perfil.AGENTE)).thenReturn(usuario);
        when(repository.save(any(Agente.class))).thenAnswer(inv -> inv.getArgument(0));

        Agente salvo = service.cadastrar(agente, "banco@email.com", "senha123");

        assertThat(salvo.getCnpj()).isEqualTo("11222333000181");
        assertThat(salvo.getUsuarioId()).isEqualTo("u1");
        assertThat(salvo.isBanco()).isTrue();
    }

    @Test
    void rejeitaCnpjDuplicadoSemCriarUsuario() {
        when(repository.existsByCnpj("11222333000181")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(agente, "banco@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("CNPJ");
        verify(usuarioService, never()).criar(any(), any(), any());
    }

    @Test
    void rejeitaEmailDuplicadoSemGravar() {
        when(repository.existsByCnpj("11222333000181")).thenReturn(false);
        doThrow(new RegraNegocioException("Já existe uma conta com este e-mail"))
                .when(usuarioService).validarEmailDisponivel("banco@email.com");

        assertThatThrownBy(() -> service.cadastrar(agente, "banco@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void atualizacaoPreservaContaDeAcesso() {
        Agente atual = new Agente();
        atual.setUsuarioId("u1");
        agente.setUsuarioId("outro");
        when(repository.findById("1")).thenReturn(Optional.of(atual));
        when(repository.existsByCnpjAndIdNot("11222333000181", "1")).thenReturn(false);
        when(repository.save(any(Agente.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.atualizar("1", agente).getUsuarioId()).isEqualTo("u1");
    }

    @Test
    void exclusaoRemoveTambemOUsuario() {
        Agente atual = new Agente();
        atual.setUsuarioId("u1");
        when(repository.findById("1")).thenReturn(Optional.of(atual));

        service.excluir("1");

        verify(repository).delete(atual);
        verify(usuarioService).excluir("u1");
    }
}
