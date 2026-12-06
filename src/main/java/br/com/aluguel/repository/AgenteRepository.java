package br.com.aluguel.repository;

import br.com.aluguel.model.Agente;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AgenteRepository extends MongoRepository<Agente, String> {

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, String id);

    Optional<Agente> findByUsuarioId(String usuarioId);

    List<Agente> findAllByOrderByNomeAsc();
}
