package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Agente;
import br.com.aluguel.model.Perfil;
import br.com.aluguel.model.Usuario;
import br.com.aluguel.repository.AgenteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Regras de negócio do cadastro de agentes (empresas e bancos). O CNPJ é único e
 * armazenado apenas com dígitos.
 */
@Service
public class AgenteService {

    private final AgenteRepository repository;
    private final UsuarioService usuarioService;

    public AgenteService(AgenteRepository repository, UsuarioService usuarioService) {
        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    public List<Agente> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    public Agente buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agente não encontrado"));
    }

    public Optional<Agente> buscarPorUsuario(String usuarioId) {
        return repository.findByUsuarioId(usuarioId);
    }

    /**
     * Cadastra o agente e cria sua conta de acesso. Todas as validações são feitas
     * antes de gravar, para não deixar um usuário sem agente em caso de erro.
     */
    public Agente cadastrar(Agente agente, String email, String senha) {
        agente.setId(null);
        agente.setCnpj(Documentos.somenteDigitos(agente.getCnpj()));
        if (repository.existsByCnpj(agente.getCnpj())) {
            throw new RegraNegocioException("Já existe um agente com este CNPJ");
        }
        usuarioService.validarEmailDisponivel(email);

        Usuario usuario = usuarioService.criar(email, senha, Perfil.AGENTE);
        agente.setUsuarioId(usuario.getId());
        return repository.save(agente);
    }

    public Agente atualizar(String id, Agente dados) {
        Agente atual = buscar(id);
        dados.setId(id);
        dados.setUsuarioId(atual.getUsuarioId());
        dados.setCnpj(Documentos.somenteDigitos(dados.getCnpj()));
        if (repository.existsByCnpjAndIdNot(dados.getCnpj(), id)) {
            throw new RegraNegocioException("Já existe outro agente com este CNPJ");
        }
        return repository.save(dados);
    }

    /** Exclui o agente e a conta de acesso associada. */
    public void excluir(String id) {
        Agente agente = buscar(id);
        repository.delete(agente);
        if (agente.getUsuarioId() != null) {
            usuarioService.excluir(agente.getUsuarioId());
        }
    }
}
