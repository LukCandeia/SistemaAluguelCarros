package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.ContratoCredito;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.SituacaoCredito;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.ContratoCreditoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Concessão e acompanhamento de contratos de crédito.
 *
 * <ul>
 *   <li>somente agentes do tipo Banco concedem contratos;</li>
 *   <li>o pedido precisa estar aprovado (ou já em execução) e sem contrato;</li>
 *   <li>o valor financiado não pode ultrapassar o valor total do pedido;</li>
 *   <li>apenas o banco que concedeu altera a situação do contrato.</li>
 * </ul>
 */
@Service
public class ContratoCreditoService {

    /** Status de pedido que admitem contrato de crédito. */
    static final Set<StatusPedido> STATUS_ELEGIVEIS =
            EnumSet.of(StatusPedido.APROVADO, StatusPedido.CONTRATO_EM_EXECUCAO);

    private final ContratoCreditoRepository repository;
    private final PedidoService pedidoService;
    private final Clock clock;

    public ContratoCreditoService(ContratoCreditoRepository repository, PedidoService pedidoService, Clock clock) {
        this.repository = repository;
        this.pedidoService = pedidoService;
        this.clock = clock;
    }

    public List<ContratoCredito> listarDoBanco(Agente banco) {
        return repository.findByBancoIdOrderByDataConcessaoDesc(banco.getId());
    }

    public Optional<ContratoCredito> buscarPorPedido(String pedidoId) {
        return repository.findByPedidoId(pedidoId);
    }

    public ContratoCredito buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Contrato não encontrado"));
    }

    /** Indica se o pedido pode receber um contrato (usado para exibir o botão na tela). */
    public boolean podeReceberContrato(Pedido pedido) {
        return STATUS_ELEGIVEIS.contains(pedido.getStatus()) && !repository.existsByPedidoId(pedido.getId());
    }

    public ContratoCredito conceder(Agente banco, String pedidoId, BigDecimal valorFinanciado,
                                    int prazoMeses, BigDecimal taxaJurosMensal) {
        exigirBanco(banco);
        Pedido pedido = pedidoService.buscar(pedidoId);
        if (!STATUS_ELEGIVEIS.contains(pedido.getStatus())) {
            throw new RegraNegocioException("Apenas pedidos aprovados podem receber contrato de crédito");
        }
        if (repository.existsByPedidoId(pedidoId)) {
            throw new RegraNegocioException("Este pedido já possui contrato de crédito");
        }
        if (valorFinanciado.compareTo(pedido.getValorTotal()) > 0) {
            throw new RegraNegocioException("O valor financiado não pode ser maior que o valor do pedido");
        }

        ContratoCredito contrato = new ContratoCredito();
        contrato.setPedidoId(pedidoId);
        contrato.setBancoId(banco.getId());
        contrato.setBancoNome(banco.getNome());
        contrato.setClienteNome(pedido.getClienteNome());
        contrato.setAutomovelDescricao(pedido.getAutomovelDescricao());
        contrato.setValorFinanciado(valorFinanciado);
        contrato.setPrazoMeses(prazoMeses);
        contrato.setTaxaJurosMensal(taxaJurosMensal);
        contrato.setSituacao(SituacaoCredito.ATIVO);
        contrato.setDataConcessao(LocalDateTime.now(clock));
        return repository.save(contrato);
    }

    public ContratoCredito alterarSituacao(String id, Agente banco, SituacaoCredito situacao) {
        ContratoCredito contrato = buscar(id);
        if (!contrato.getBancoId().equals(banco.getId())) {
            throw new AccessDeniedException("Apenas o banco que concedeu o contrato pode alterá-lo");
        }
        contrato.setSituacao(situacao);
        return repository.save(contrato);
    }

    private static void exigirBanco(Agente agente) {
        if (!agente.isBanco()) {
            throw new AccessDeniedException("Apenas agentes do tipo Banco concedem contratos de crédito");
        }
    }
}
