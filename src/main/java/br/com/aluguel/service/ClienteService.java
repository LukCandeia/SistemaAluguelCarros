package br.com.aluguel.service;

import br.com.aluguel.exception.RecursoNaoEncontradoException;
import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Cliente;
import br.com.aluguel.model.Emprego;
import br.com.aluguel.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    public Cliente buscar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    public Cliente cadastrar(Cliente cliente) {
        cliente.setId(null);
        prepararEValidar(cliente);
        if (repository.existsByCpf(cliente.getCpf())) {
            throw new RegraNegocioException("Já existe um cliente com este CPF");
        }
        return repository.save(cliente);
    }

    public Cliente atualizar(String id, Cliente dados) {
        buscar(id);
        dados.setId(id);
        prepararEValidar(dados);
        if (repository.existsByCpfAndIdNot(dados.getCpf(), id)) {
            throw new RegraNegocioException("Já existe outro cliente com este CPF");
        }
        return repository.save(dados);
    }

    public void excluir(String id) {
        repository.delete(buscar(id));
    }

    private void prepararEValidar(Cliente cliente) {
        cliente.setCpf(somenteDigitos(cliente.getCpf()));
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
        cliente.setEmpregos(new java.util.ArrayList<>(empregos));
    }

    private static String somenteDigitos(String valor) {
        return valor == null ? null : valor.replaceAll("\\D", "");
    }
}
