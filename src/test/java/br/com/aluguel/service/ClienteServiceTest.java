package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.ClienteRepository;
import br.com.aluguel.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ClienteService service;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setNome("Maria Silva");
        cliente.setCpf("529.982.247-25");
        cliente.setRg("MG1234567");
        cliente.setProfissao("Analista");
    }

    @Test
    void cadastraClienteNormalizandoCpfEDescartandoVinculosVazios() {
        cliente.setEmpregos(new ArrayList<>(List.of(
                new Emprego("Empresa A", new BigDecimal("3000")),
                new Emprego(),
                new Emprego("", null))));
        Usuario usuario = new Usuario("maria@email.com", "hash", Perfil.CLIENTE);
        usuario.setId("u1");
        when(repository.existsByCpf("52998224725")).thenReturn(false);
        when(usuarioService.criar("maria@email.com", "senha123", Perfil.CLIENTE)).thenReturn(usuario);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        Cliente salvo = service.cadastrar(cliente, "maria@email.com", "senha123");

        assertThat(salvo.getUsuarioId()).isEqualTo("u1");
        assertThat(salvo.getCpf()).isEqualTo("52998224725");
        assertThat(salvo.getEmpregos()).hasSize(1);
        assertThat(salvo.rendaTotal()).isEqualByComparingTo("3000");
    }

    @Test
    void rejeitaMaisDeTresVinculos() {
        cliente.setEmpregos(new ArrayList<>(List.of(
                new Emprego("A", BigDecimal.ONE),
                new Emprego("B", BigDecimal.ONE),
                new Emprego("C", BigDecimal.ONE),
                new Emprego("D", BigDecimal.ONE))));

        assertThatThrownBy(() -> service.cadastrar(cliente, "maria@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("no máximo 3");
        verify(repository, never()).save(any());
    }

    @Test
    void rejeitaRendimentoNaoPositivo() {
        cliente.setEmpregos(new ArrayList<>(List.of(new Emprego("A", BigDecimal.ZERO))));

        assertThatThrownBy(() -> service.cadastrar(cliente, "maria@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void rejeitaRendimentoSemEntidade() {
        cliente.setEmpregos(new ArrayList<>(List.of(new Emprego(" ", BigDecimal.TEN))));

        assertThatThrownBy(() -> service.cadastrar(cliente, "maria@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void rejeitaCpfDuplicadoNoCadastro() {
        when(repository.existsByCpf("52998224725")).thenReturn(true);

        assertThatThrownBy(() -> service.cadastrar(cliente, "maria@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("CPF");
        verify(usuarioService, never()).criar(any(), any(), any());
    }

    @Test
    void naoCriaUsuarioQuandoEmailJaExiste() {
        when(repository.existsByCpf("52998224725")).thenReturn(false);
        org.mockito.Mockito.doThrow(new RegraNegocioException("Já existe uma conta com este e-mail"))
                .when(usuarioService).validarEmailDisponivel("maria@email.com");

        assertThatThrownBy(() -> service.cadastrar(cliente, "maria@email.com", "senha123"))
                .isInstanceOf(RegraNegocioException.class);
        verify(usuarioService, never()).criar(any(), any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void atualizacaoPreservaContaDeAcesso() {
        Cliente atual = new Cliente();
        atual.setUsuarioId("u1");
        cliente.setUsuarioId("outro");
        when(repository.findById("1")).thenReturn(Optional.of(atual));
        when(repository.existsByCpfAndIdNot("52998224725", "1")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.atualizar("1", cliente).getUsuarioId()).isEqualTo("u1");
    }

    @Test
    void exclusaoRemoveTambemOUsuario() {
        Cliente atual = new Cliente();
        atual.setUsuarioId("u1");
        when(repository.findById("1")).thenReturn(Optional.of(atual));

        service.excluir("1");

        verify(repository).delete(atual);
        verify(usuarioService).excluir("u1");
    }

    @Test
    void naoExcluiClienteComPedidoAtivo() {
        when(repository.findById("1")).thenReturn(Optional.of(new Cliente()));
        when(pedidoRepository.existsByClienteIdAndStatusIn("1", StatusPedido.ATIVOS)).thenReturn(true);

        assertThatThrownBy(() -> service.excluir("1")).isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void rejeitaCpfDeOutroClienteNaAtualizacao() {
        when(repository.findById("1")).thenReturn(Optional.of(new Cliente()));
        when(repository.existsByCpfAndIdNot("52998224725", "1")).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar("1", cliente))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void falhaAoBuscarClienteInexistente() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar("x"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
