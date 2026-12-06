package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.repository.AutomovelRepository;
import br.com.aluguel.repository.PedidoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Year;
import java.util.List;
import java.util.Locale;

/**
 * Regras de negócio dos automóveis.
 *
 * <ul>
 *   <li>o proprietário é sempre o cliente ou a instituição do usuário que cadastrou;</li>
 *   <li>apenas o proprietário altera, exclui ou muda a disponibilidade do veículo;</li>
 *   <li>placa e matrícula são únicas;</li>
 *   <li>o ano não pode ser posterior ao ano seguinte ao atual;</li>
 *   <li>automóvel com pedido ativo não pode ser excluído.</li>
 * </ul>
 */
@Service
public class AutomovelService {

    private final AutomovelRepository repository;
    private final PedidoRepository pedidoRepository;
    private final Clock clock;

    public AutomovelService(AutomovelRepository repository, PedidoRepository pedidoRepository, Clock clock) {
        this.repository = repository;
        this.pedidoRepository = pedidoRepository;
        this.clock = clock;
    }

    /** Catálogo: automóveis disponíveis para aluguel, de qualquer proprietário. */
    public List<Automovel> listarDisponiveis() {
        return repository.findByDisponivelParaAluguelTrueOrderByMarcaAscModeloAsc();
    }

    public List<Automovel> listarDoProprietario(Proprietario proprietario) {
        return repository.findByProprietarioTipoAndProprietarioReferenciaIdOrderByMarcaAscModeloAsc(
                proprietario.getTipo(), proprietario.getReferenciaId());
    }

    public Automovel buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Automóvel não encontrado"));
    }

    public Automovel cadastrar(Automovel automovel, Proprietario proprietario) {
        automovel.setId(null);
        automovel.setProprietario(proprietario);
        automovel.setDisponivelParaAluguel(true);
        normalizarEValidar(automovel);
        if (repository.existsByPlaca(automovel.getPlaca())) {
            throw new RegraNegocioException("Já existe um automóvel com esta placa");
        }
        if (repository.existsByMatricula(automovel.getMatricula())) {
            throw new RegraNegocioException("Já existe um automóvel com esta matrícula");
        }
        return repository.save(automovel);
    }

    public Automovel atualizar(String id, Automovel dados, Proprietario solicitante) {
        Automovel atual = buscarDoProprietario(id, solicitante);
        dados.setId(id);
        dados.setProprietario(atual.getProprietario());
        dados.setDisponivelParaAluguel(atual.isDisponivelParaAluguel());
        normalizarEValidar(dados);
        if (repository.existsByPlacaAndIdNot(dados.getPlaca(), id)) {
            throw new RegraNegocioException("Já existe outro automóvel com esta placa");
        }
        if (repository.existsByMatriculaAndIdNot(dados.getMatricula(), id)) {
            throw new RegraNegocioException("Já existe outro automóvel com esta matrícula");
        }
        return repository.save(dados);
    }

    /** Retira o automóvel do catálogo ou o coloca de volta. */
    public Automovel alternarDisponibilidade(String id, Proprietario solicitante) {
        Automovel automovel = buscarDoProprietario(id, solicitante);
        automovel.setDisponivelParaAluguel(!automovel.isDisponivelParaAluguel());
        return repository.save(automovel);
    }

    public void excluir(String id, Proprietario solicitante) {
        Automovel automovel = buscarDoProprietario(id, solicitante);
        if (pedidoRepository.existsByAutomovelIdAndStatusIn(id, StatusPedido.ATIVOS)) {
            throw new RegraNegocioException(
                    "Este automóvel possui pedidos ativos e não pode ser excluído. Retire-o do catálogo.");
        }
        repository.delete(automovel);
    }

    public Automovel buscarDoProprietario(String id, Proprietario solicitante) {
        Automovel automovel = buscar(id);
        if (!automovel.getProprietario().mesmoQue(solicitante)) {
            throw new AccessDeniedException("Apenas o proprietário pode alterar este automóvel");
        }
        return automovel;
    }

    private void normalizarEValidar(Automovel automovel) {
        automovel.setPlaca(automovel.getPlaca().replace("-", "").toUpperCase(Locale.ROOT));
        automovel.setMatricula(automovel.getMatricula().trim().toUpperCase(Locale.ROOT));
        int anoMaximo = Year.now(clock).getValue() + 1;
        if (automovel.getAno() > anoMaximo) {
            throw new RegraNegocioException("O ano não pode ser posterior a " + anoMaximo);
        }
    }
}
