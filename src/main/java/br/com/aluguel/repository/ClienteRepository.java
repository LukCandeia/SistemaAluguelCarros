package br.com.aluguel.repository;

import br.com.aluguel.model.Cliente;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends MongoRepository<Cliente, String> {

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, String id);

    Optional<Cliente> findByUsuarioId(String usuarioId);

    List<Cliente> findAllByOrderByNomeAsc();
}
