package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.StatusPedido;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.repository.ClienteRepository;
import br.com.aluguel.repository.PedidoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio do cadastro de clientes.
 *
 * <ul>
 *   <li>CPF único, armazenado apenas com dígitos;</li>
 *   <li>no máximo {@value Cliente#MAX_EMPREGOS} vínculos empregatícios;</li>
 *   <li>cada vínculo exige entidade empregadora e rendimento positivo;</li>
 *   <li>cliente com pedidos ativos não pode excluir o cadastro.</li>
 * </ul>
 */
@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final UsuarioService usuarioService;
    private final PedidoRepository pedidoRepository;

    public ClienteService(ClienteRepository repository, UsuarioService usuarioService,
                          PedidoRepository pedidoRepository) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.pedidoRepository = pedidoRepository;
    }

    public List<Cliente> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    public Cliente buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    public Optional<Cliente> buscarPorUsuario(String usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    /**
     * Cadastra o cliente e cria sua conta de acesso. Todas as validações são feitas
     * antes de gravar, para não deixar um usuário sem cliente em caso de erro.
     */
    public Cliente cadastrar(Cliente cliente, String email, String senha) {
        cliente.setId(null);
        prepararEValidar(cliente);
        if (repository.existsByCpf(cliente.getCpf())) {
            throw new RegraNegocioException("Já existe um cliente com este CPF");
        }
        usuarioService.validarEmailDisponivel(email);

        Usuario usuario = usuarioService.criar(email, senha, Perfil.CLIENTE);
        cliente.setUsuarioId(usuario.getId());
        return repository.save(cliente);
    }

    public Cliente atualizar(String id, Cliente dados) {
        Cliente atual = buscar(id);
        dados.setId(id);
        dados.setUsuarioId(atual.getUsuarioId());
        prepararEValidar(dados);
        if (repository.existsByCpfAndIdNot(dados.getCpf(), id)) {
            throw new RegraNegocioException("Já existe outro cliente com este CPF");
        }
        return repository.save(dados);
    }

    /** Exclui o cliente e a conta de acesso associada. */
    public void excluir(String id) {
        Cliente cliente = buscar(id);
        if (pedidoRepository.existsByClienteIdAndStatusIn(id, StatusPedido.ATIVOS)) {
            throw new RegraNegocioException(
                    "Não é possível excluir o cadastro com pedidos ativos. Cancele-os antes.");
        }
        repository.delete(cliente);
        if (cliente.getUsuarioId() != null) {
            usuarioService.excluir(cliente.getUsuarioId());
        }
    }

    private void prepararEValidar(Cliente cliente) {
        cliente.setCpf(Documentos.somenteDigitos(cliente.getCpf()));
        List<Emprego> empregos = cliente.getEmpregos().stream()
                .filter(e -> e != null && !e.isVazio())
                .toList();
        if (empregos.size() > Cliente.MAX_EMPREGOS) {
            throw new RegraNegocioException(
                    "Um cliente pode ter no máximo " + Cliente.MAX_EMPREGOS + " vínculos empregatícios");
        }
        for (Emprego e : empregos) {
            if (e.getEntidadeEmpregadora() == null || e.getEntidadeEmpregadora().isBlank()) {
                throw new RegraNegocioException("Informe a entidade empregadora de cada rendimento");
            }
            if (e.getRendimento() == null || e.getRendimento().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RegraNegocioException("O rendimento deve ser maior que zero");
            }
        }
        cliente.setEmpregos(new ArrayList<>(empregos));
    }
}
