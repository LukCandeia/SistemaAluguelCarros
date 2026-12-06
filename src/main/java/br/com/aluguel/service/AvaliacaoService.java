package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.AvaliacaoFinanceira;
import br.com.aluguel.model.Parecer;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.PedidoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Avaliação financeira dos pedidos, feita exclusivamente por agentes.
 *
 * <ul>
 *   <li>apenas pedidos em análise podem ser avaliados;</li>
 *   <li>a avaliação registra o agente, a data, o parecer e uma justificativa obrigatória;</li>
 *   <li>o status do pedido passa a Aprovado ou Reprovado conforme o parecer.</li>
 * </ul>
 */
@Service
public class AvaliacaoService {

    private final PedidoRepository repository;
    private final PedidoService pedidoService;
    private final Clock clock;

    public AvaliacaoService(PedidoRepository repository, PedidoService pedidoService, Clock clock) {
        this.repository = repository;
        this.pedidoService = pedidoService;
        this.clock = clock;
    }

    /** Pedidos aguardando análise, do mais antigo para o mais recente. */
    public List<Pedido> listarPendentes() {
        return repository.findByStatusOrderByDataCriacaoAsc(StatusPedido.EM_ANALISE);
    }

    public List<Pedido> listarAvaliadosPor(Agente agente) {
        return repository.findByAgenteResponsavelIdOrderByAvaliacaoDataAnaliseDesc(agente.getId());
    }

    public Pedido avaliar(String pedidoId, Agente agente, Parecer parecer, String observacao, String responsavel) {
        if (parecer == null) {
            throw new RegraNegocioException("Informe o parecer");
        }
        if (observacao == null || observacao.isBlank()) {
            throw new RegraNegocioException("Informe a justificativa da avaliação");
        }
        Pedido pedido = pedidoService.buscar(pedidoId);
        AvaliacaoFinanceira avaliacao = new AvaliacaoFinanceira(
                agente.getId(), agente.getNome(), LocalDateTime.now(clock), parecer, observacao.trim());
        pedido.registrarAvaliacao(avaliacao, responsavel);
        return repository.save(pedido);
    }
}
