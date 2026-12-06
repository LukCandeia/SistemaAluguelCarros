package br.com.aluguel.repository;

import br.com.aluguel.model.Pedido;
import br.com.aluguel.model.StatusPedido;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface PedidoRepository extends MongoRepository<Pedido, String> {

    List<Pedido> findByClienteIdOrderByDataCriacaoDesc(String clienteId);

    List<Pedido> findByStatusOrderByDataCriacaoAsc(StatusPedido status);

    List<Pedido> findByAgenteResponsavelIdOrderByAvaliacaoDataAnaliseDesc(String agenteId);

    boolean existsByAutomovelIdAndStatusIn(String automovelId, Collection<StatusPedido> status);

    boolean existsByClienteIdAndStatusIn(String clienteId, Collection<StatusPedido> status);

    /**
     * Existe pedido ativo do automóvel cujo período se sobrepõe a [inicio, fim)?
     * Dois períodos se sobrepõem quando um começa antes de o outro terminar e vice-versa.
     * O pedido {@code ignorarId} é desconsiderado (usado ao editar o próprio pedido); é um
     * ObjectId porque a comparação é feita diretamente com o campo _id do MongoDB.
     */
    @Query(value = "{ 'automovelId': ?0, 'status': { $in: ?1 }, '_id': { $ne: ?4 },"
            + " 'dataInicio': { $lt: ?3 }, 'dataFim': { $gt: ?2 } }", exists = true)
    boolean existeConflito(String automovelId, Collection<StatusPedido> status,
                           LocalDate inicio, LocalDate fim, ObjectId ignorarId);
}
