package br.com.aluguel.model;

import br.com.aluguel.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StatusPedidoTest {

    @Test
    void transicoesPermitidas() {
        assertThat(StatusPedido.EM_ANALISE.podeTransitarPara(StatusPedido.APROVADO)).isTrue();
        assertThat(StatusPedido.EM_ANALISE.podeTransitarPara(StatusPedido.REPROVADO)).isTrue();
        assertThat(StatusPedido.EM_ANALISE.podeTransitarPara(StatusPedido.CANCELADO)).isTrue();
        assertThat(StatusPedido.APROVADO.podeTransitarPara(StatusPedido.CONTRATO_EM_EXECUCAO)).isTrue();
        assertThat(StatusPedido.APROVADO.podeTransitarPara(StatusPedido.CANCELADO)).isTrue();
    }

    @Test
    void pedidoCanceladoNaoPodeSerAprovadoNemExecutado() {
        assertThat(StatusPedido.CANCELADO.podeTransitarPara(StatusPedido.APROVADO)).isFalse();
        assertThat(StatusPedido.CANCELADO.podeTransitarPara(StatusPedido.CONTRATO_EM_EXECUCAO)).isFalse();
    }

    @Test
    void naoExecutaPedidoAindaEmAnalise() {
        assertThat(StatusPedido.EM_ANALISE.podeTransitarPara(StatusPedido.CONTRATO_EM_EXECUCAO)).isFalse();
    }

    @Test
    void alterarStatusRegistraHistoricoERejeitaTransicaoInvalida() {
        Pedido pedido = new Pedido();
        pedido.alterarStatus(StatusPedido.EM_ANALISE, LocalDateTime.now(), "ana");
        pedido.alterarStatus(StatusPedido.CANCELADO, LocalDateTime.now(), "ana");

        assertThat(pedido.getHistoricoStatus()).extracting(HistoricoStatus::getStatus)
                .containsExactly(StatusPedido.EM_ANALISE, StatusPedido.CANCELADO);
        assertThatThrownBy(() -> pedido.alterarStatus(StatusPedido.APROVADO, LocalDateTime.now(), "agente"))
                .isInstanceOf(RegraNegocioException.class);
    }
}
