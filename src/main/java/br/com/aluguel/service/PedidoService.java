package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.model.TipoProprietario;
import br.com.aluguel.repository.PedidoRepository;
import org.bson.types.ObjectId;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Regras de negócio dos pedidos de aluguel feitos pelo cliente.
 *
 * <ul>
 *   <li>o cliente cria, edita, consulta e cancela apenas os próprios pedidos;</li>
 *   <li>o automóvel precisa estar disponível e não pode ser do próprio cliente;</li>
 *   <li>a retirada não pode ser no passado e a devolução deve ser posterior à retirada;</li>
 *   <li>não pode haver dois pedidos ativos do mesmo automóvel com períodos sobrepostos;</li>
 *   <li>só é possível editar enquanto o pedido está em análise;</li>
 *   <li>as mudanças de status respeitam {@link StatusPedido#podeTransitarPara}.</li>
 * </ul>
 */
@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final AutomovelService automovelService;
    private final Clock clock;

    public PedidoService(PedidoRepository repository, AutomovelService automovelService, Clock clock) {
        this.repository = repository;
        this.automovelService = automovelService;
        this.clock = clock;
    }

    public List<Pedido> listarDoCliente(Cliente cliente) {
        return repository.findByClienteIdOrderByDataCriacaoDesc(cliente.getId());
    }

    public Pedido buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
    }

    /** Busca um pedido garantindo que pertence ao cliente informado. */
    public Pedido buscarDoCliente(String id, Cliente cliente) {
        Pedido pedido = buscar(id);
        if (!pedido.getClienteId().equals(cliente.getId())) {
            throw new AccessDeniedException("Este pedido pertence a outro cliente");
        }
        return pedido;
    }

    public Pedido criar(Cliente cliente, String automovelId, LocalDate inicio, LocalDate fim, String responsavel) {
        Automovel automovel = automovelService.buscar(automovelId);
        if (!automovel.isDisponivelParaAluguel()) {
            throw new RegraNegocioException("Este automóvel não está disponível para aluguel");
        }
        if (automovel.getProprietario().getTipo() == TipoProprietario.CLIENTE
                && automovel.getProprietario().getReferenciaId().equals(cliente.getId())) {
            throw new RegraNegocioException("Você não pode alugar o próprio automóvel");
        }
        validarPeriodo(automovelId, inicio, fim, new ObjectId());

        Pedido pedido = new Pedido();
        pedido.setClienteId(cliente.getId());
        pedido.setClienteNome(cliente.getNome());
        pedido.setAutomovelId(automovel.getId());
        pedido.setAutomovelDescricao(automovel.getDescricao() + " - " + automovel.getPlaca());
        pedido.setProprietarioAutomovel(automovel.getProprietario());
        pedido.setValorDiaria(automovel.getValorDiaria());
        pedido.setDataInicio(inicio);
        pedido.setDataFim(fim);
        pedido.setDataCriacao(agora());
        pedido.alterarStatus(StatusPedido.EM_ANALISE, agora(), responsavel);
        return repository.save(pedido);
    }

    public Pedido editarPeriodo(String id, Cliente cliente, LocalDate inicio, LocalDate fim) {
        Pedido pedido = buscarDoCliente(id, cliente);
        if (!pedido.isEditavel()) {
            throw new RegraNegocioException("Apenas pedidos em análise podem ser editados");
        }
        validarPeriodo(pedido.getAutomovelId(), inicio, fim, new ObjectId(id));
        pedido.setDataInicio(inicio);
        pedido.setDataFim(fim);
        return repository.save(pedido);
    }

    public Pedido cancelar(String id, Cliente cliente, String responsavel) {
        Pedido pedido = buscarDoCliente(id, cliente);
        pedido.alterarStatus(StatusPedido.CANCELADO, agora(), responsavel);
        return repository.save(pedido);
    }

    /** O cliente confirma um pedido aprovado, iniciando a execução do contrato. */
    public Pedido confirmarExecucao(String id, Cliente cliente, String responsavel) {
        Pedido pedido = buscarDoCliente(id, cliente);
        pedido.alterarStatus(StatusPedido.CONTRATO_EM_EXECUCAO, agora(), responsavel);
        return repository.save(pedido);
    }

    private void validarPeriodo(String automovelId, LocalDate inicio, LocalDate fim, ObjectId ignorar) {
        if (inicio.isBefore(LocalDate.now(clock))) {
            throw new RegraNegocioException("A data de retirada não pode estar no passado");
        }
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("A data de devolução deve ser posterior à data de retirada");
        }
        if (repository.existeConflito(automovelId, StatusPedido.ATIVOS, inicio, fim, ignorar)) {
            throw new RegraNegocioException("O automóvel já possui um pedido para parte deste período");
        }
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(clock);
    }
}
