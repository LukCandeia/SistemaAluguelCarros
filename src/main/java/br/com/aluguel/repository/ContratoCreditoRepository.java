package br.com.aluguel.repository;

import br.com.aluguel.model.ContratoCredito;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ContratoCreditoRepository extends MongoRepository<ContratoCredito, String> {

    Optional<ContratoCredito> findByPedidoId(String pedidoId);

    boolean existsByPedidoId(String pedidoId);

    List<ContratoCredito> findByBancoIdOrderByDataConcessaoDesc(String bancoId);
}
