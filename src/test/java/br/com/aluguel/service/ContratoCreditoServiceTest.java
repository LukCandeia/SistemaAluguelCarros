package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.ContratoCredito;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.SituacaoCredito;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.model.TipoAgente;
import br.com.aluguel.repository.ContratoCreditoRepository;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratoCreditoServiceTest {

    private static final BigDecimal MIL = new BigDecimal("1000");

    @Mock
    private ContratoCreditoRepository repository;

    @Mock
    private PedidoService pedidoService;

    private ContratoCreditoService service;
    private Agente banco;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T12:00:00Z"), ZoneId.of("UTC"));
        service = new ContratoCreditoService(repository, pedidoService, clock);
        banco = agente("b1", TipoAgente.BANCO);

        pedido = new Pedido();
        pedido.setId("p1");
        pedido.setStatus(StatusPedido.APROVADO);
        pedido.setValorDiaria(new BigDecimal("500"));
        pedido.setDataInicio(LocalDate.of(2026, 6, 10));
        pedido.setDataFim(LocalDate.of(2026, 6, 12));
    }

    @Test
    void bancoConcedeContratoAtivoParaPedidoAprovado() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);
        when(repository.save(any(ContratoCredito.class))).thenAnswer(inv -> inv.getArgument(0));

        ContratoCredito contrato = service.conceder(banco, "p1", MIL, 12, BigDecimal.ONE);

        assertThat(contrato.getSituacao()).isEqualTo(SituacaoCredito.ATIVO);
        assertThat(contrato.getBancoId()).isEqualTo("b1");
        assertThat(contrato.getPedidoId()).isEqualTo("p1");
    }

    @Test
    void empresaNaoConcedeContrato() {
        assertThatThrownBy(() -> service.conceder(agente("e1", TipoAgente.EMPRESA), "p1", MIL, 12, BigDecimal.ONE))
                .isInstanceOf(AccessDeniedException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void naoConcedeParaPedidoNaoAprovado() {
        pedido.setStatus(StatusPedido.EM_ANALISE);
        when(pedidoService.buscar("p1")).thenReturn(pedido);

        assertThatThrownBy(() -> service.conceder(banco, "p1", MIL, 12, BigDecimal.ONE))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoConcedeSegundoContrato() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);
        when(repository.existsByPedidoId("p1")).thenReturn(true);

        assertThatThrownBy(() -> service.conceder(banco, "p1", MIL, 12, BigDecimal.ONE))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já possui");
    }

    @Test
    void valorFinanciadoNaoUltrapassaValorDoPedido() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);

        assertThatThrownBy(() -> service.conceder(banco, "p1", new BigDecimal("1000.01"), 12, BigDecimal.ONE))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void parcelaPelaTabelaPrice() {
        ContratoCredito contrato = new ContratoCredito();
        contrato.setValorFinanciado(MIL);
        contrato.setPrazoMeses(12);
        contrato.setTaxaJurosMensal(BigDecimal.ONE);
        assertThat(contrato.getValorParcela()).isEqualByComparingTo("88.85");

        contrato.setTaxaJurosMensal(BigDecimal.ZERO);
        assertThat(contrato.getValorParcela()).isEqualByComparingTo("83.33");
    }

    @Test
    void outroBancoNaoAlteraSituacao() {
        ContratoCredito contrato = new ContratoCredito();
        contrato.setBancoId("b1");
        when(repository.findById("c1")).thenReturn(Optional.of(contrato));

        assertThatThrownBy(() -> service.alterarSituacao("c1", agente("b2", TipoAgente.BANCO), SituacaoCredito.QUITADO))
                .isInstanceOf(AccessDeniedException.class);
    }

    private static Agente agente(String id, TipoAgente tipo) {
        Agente agente = new Agente();
        agente.setId(id);
        agente.setNome("Agente " + id);
        agente.setTipo(tipo);
        return agente;
    }
}
