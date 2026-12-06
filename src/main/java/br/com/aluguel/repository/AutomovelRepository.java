package br.com.aluguel.repository;

import br.com.aluguel.model.Automovel;
import br.com.aluguel.model.TipoProprietario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AutomovelRepository extends MongoRepository<Automovel, String> {

    List<Automovel> findByDisponivelParaAluguelTrueOrderByMarcaAscModeloAsc();

    List<Automovel> findByProprietarioTipoAndProprietarioReferenciaIdOrderByMarcaAscModeloAsc(
            TipoProprietario tipo, String referenciaId);

    boolean existsByPlaca(String placa);

    boolean existsByPlacaAndIdNot(String placa, String id);

    boolean existsByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, String id);
}
