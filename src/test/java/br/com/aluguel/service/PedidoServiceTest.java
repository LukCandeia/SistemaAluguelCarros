package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.model.TipoProprietario;
import br.com.aluguel.repository.PedidoRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 6, 1);

    @Mock
    private PedidoRepository repository;

    @Mock
    private AutomovelService automovelService;

    private PedidoService service;
    private Cliente cliente;
    private Automovel automovel;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T12:00:00Z"), ZoneId.of("UTC"));
        service = new PedidoService(repository, automovelService, clock);

        cliente = new Cliente();
        cliente.setId("c1");
        cliente.setNome("Ana");

        automovel = new Automovel();
        automovel.setId("a1");
        automovel.setMarca("Fiat");
        automovel.setModelo("Argo");
        automovel.setAno(2024);
        automovel.setPlaca("ABC1D23");
        automovel.setValorDiaria(new BigDecimal("100"));
        automovel.setProprietario(new Proprietario(TipoProprietario.EMPRESA, "e1", "Locadora"));
    }

    @Test
    void criaPedidoEmAnaliseComHistoricoEValor() {
        when(automovelService.buscar("a1")).thenReturn(automovel);
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido pedido = service.criar(cliente, "a1", HOJE.plusDays(1), HOJE.plusDays(4), "ana@email.com");

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.EM_ANALISE);
        assertThat(pedido.getHistoricoStatus()).hasSize(1);
        assertThat(pedido.getQuantidadeDiarias()).isEqualTo(3);
        assertThat(pedido.getValorTotal()).isEqualByComparingTo("300");
        assertThat(pedido.getClienteId()).isEqualTo("c1");
    }

    @Test
    void naoPermiteAlugarOProprioAutomovel() {
        automovel.setProprietario(new Proprietario(TipoProprietario.CLIENTE, "c1", "Ana"));
        when(automovelService.buscar("a1")).thenReturn(automovel);

        assertThatThrownBy(() -> service.criar(cliente, "a1", HOJE, HOJE.plusDays(2), "ana"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("próprio");
    }

    @Test
    void naoPermiteAutomovelIndisponivel() {
        automovel.setDisponivelParaAluguel(false);
        when(automovelService.buscar("a1")).thenReturn(automovel);

        assertThatThrownBy(() -> service.criar(cliente, "a1", HOJE, HOJE.plusDays(2), "ana"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void rejeitaRetiradaNoPassadoEDevolucaoAntesDaRetirada() {
        when(automovelService.buscar("a1")).thenReturn(automovel);

        assertThatThrownBy(() -> service.criar(cliente, "a1", HOJE.minusDays(1), HOJE.plusDays(2), "ana"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("passado");
        assertThatThrownBy(() -> service.criar(cliente, "a1", HOJE.plusDays(3), HOJE.plusDays(3), "ana"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("posterior");
    }

    @Test
    void rejeitaPeriodoSobrepostoAOutroPedidoAtivo() {
        when(automovelService.buscar("a1")).thenReturn(automovel);
        when(repository.existeConflito(eq("a1"), eq(StatusPedido.ATIVOS), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.criar(cliente, "a1", HOJE, HOJE.plusDays(2), "ana"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("período");
        verify(repository, never()).save(any());
    }

    @Test
    void clienteNaoAcessaPedidoDeOutro() {
        Pedido pedido = new Pedido();
        pedido.setClienteId("outro");
        when(repository.findById("p1")).thenReturn(Optional.of(pedido));

        assertThatThrownBy(() -> service.cancelar("p1", cliente, "ana"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void edicaoSoEmAnaliseEIgnoraOProprioPedidoNoConflito() {
        String id = new ObjectId().toHexString();
        Pedido pedido = pedidoDoCliente(StatusPedido.EM_ANALISE);
        when(repository.findById(id)).thenReturn(Optional.of(pedido));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        service.editarPeriodo(id, cliente, HOJE.plusDays(5), HOJE.plusDays(7));

        verify(repository).existeConflito("a1", StatusPedido.ATIVOS, HOJE.plusDays(5), HOJE.plusDays(7),
                new ObjectId(id));
        assertThat(pedido.getDataInicio()).isEqualTo(HOJE.plusDays(5));
    }

    @Test
    void naoEditaPedidoAprovado() {
        String id = new ObjectId().toHexString();
        when(repository.findById(id)).thenReturn(Optional.of(pedidoDoCliente(StatusPedido.APROVADO)));

        assertThatThrownBy(() -> service.editarPeriodo(id, cliente, HOJE.plusDays(5), HOJE.plusDays(7)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void confirmaApenasPedidoAprovado() {
        when(repository.findById("p1")).thenReturn(Optional.of(pedidoDoCliente(StatusPedido.EM_ANALISE)));

        assertThatThrownBy(() -> service.confirmarExecucao("p1", cliente, "ana"))
                .isInstanceOf(RegraNegocioException.class);
    }

    private Pedido pedidoDoCliente(StatusPedido status) {
        Pedido pedido = new Pedido();
        pedido.setClienteId("c1");
        pedido.setAutomovelId("a1");
        pedido.setStatus(status);
        return pedido;
    }
}
