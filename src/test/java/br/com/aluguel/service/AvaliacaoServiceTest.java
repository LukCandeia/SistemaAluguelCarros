package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Parecer;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvaliacaoServiceTest {

    @Mock
    private PedidoRepository repository;

    @Mock
    private PedidoService pedidoService;

    private AvaliacaoService service;
    private Agente agente;
    private Pedido pedido;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T12:00:00Z"), ZoneId.of("UTC"));
        service = new AvaliacaoService(repository, pedidoService, clock);
        agente = new Agente();
        agente.setId("ag1");
        agente.setNome("Banco Teste");
        pedido = new Pedido();
        pedido.alterarStatus(StatusPedido.EM_ANALISE, LocalDateTime.now(clock), "cliente");
    }

    @Test
    void aprovacaoRegistraAgenteDataEMudaStatus() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido avaliado = service.avaliar("p1", agente, Parecer.APROVADO, " Renda compatível ", "banco@email.com");

        assertThat(avaliado.getStatus()).isEqualTo(StatusPedido.APROVADO);
        assertThat(avaliado.getAgenteResponsavelId()).isEqualTo("ag1");
        assertThat(avaliado.getAvaliacao().getAgenteNome()).isEqualTo("Banco Teste");
        assertThat(avaliado.getAvaliacao().getDataAnalise()).isEqualTo(LocalDateTime.of(2026, 6, 1, 12, 0));
        assertThat(avaliado.getAvaliacao().getObservacao()).isEqualTo("Renda compatível");
        assertThat(avaliado.getHistoricoStatus()).hasSize(2);
    }

    @Test
    void reprovacaoMudaStatusParaReprovado() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.avaliar("p1", agente, Parecer.REPROVADO, "Renda insuficiente", "x").getStatus())
                .isEqualTo(StatusPedido.REPROVADO);
    }

    @Test
    void naoAvaliaPedidoCancelado() {
        pedido.alterarStatus(StatusPedido.CANCELADO, LocalDateTime.now(), "cliente");
        when(pedidoService.buscar("p1")).thenReturn(pedido);

        assertThatThrownBy(() -> service.avaliar("p1", agente, Parecer.APROVADO, "ok", "x"))
                .isInstanceOf(RegraNegocioException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void naoAvaliaDuasVezes() {
        when(pedidoService.buscar("p1")).thenReturn(pedido);
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
        service.avaliar("p1", agente, Parecer.APROVADO, "ok", "x");

        assertThatThrownBy(() -> service.avaliar("p1", agente, Parecer.REPROVADO, "mudei", "x"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void exigeJustificativa() {
        assertThatThrownBy(() -> service.avaliar("p1", agente, Parecer.APROVADO, "  ", "x"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("justificativa");
    }
}
