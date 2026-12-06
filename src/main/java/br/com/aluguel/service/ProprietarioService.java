package br.com.aluguel.service;

import br.com.aluguel.exception.RegraNegocioException;
import br.com.aluguel.model.Proprietario;
import br.com.aluguel.model.TipoProprietario;
import br.com.aluguel.repository.AgenteRepository;
import br.com.aluguel.repository.ClienteRepository;
import org.springframework.stereotype.Service;

/**
 * Descobre qual proprietário (cliente, empresa ou banco) corresponde a um usuário logado.
 */
@Service
public class ProprietarioService {

    private final ClienteRepository clienteRepository;
    private final AgenteRepository agenteRepository;

    public ProprietarioService(ClienteRepository clienteRepository, AgenteRepository agenteRepository) {
        this.clienteRepository = clienteRepository;
        this.agenteRepository = agenteRepository;
    }

    public Proprietario doUsuario(String usuarioId) {
        return clienteRepository.findByUsuarioId(usuarioId)
                .map(c -> new Proprietario(TipoProprietario.CLIENTE, c.getId(), c.getNome()))
                .or(() -> agenteRepository.findByUsuarioId(usuarioId)
                        .map(a -> new Proprietario(TipoProprietario.de(a.getTipo()), a.getId(), a.getNome())))
                .orElseThrow(() -> new RegraNegocioException("Usuário sem cadastro de cliente ou agente"));
    }
}
