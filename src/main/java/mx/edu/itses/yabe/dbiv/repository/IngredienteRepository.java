package mx.edu.itses.yabe.dbiv.repository;

import mx.edu.itses.yabe.dbiv.dto.IngredienteCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Ingrediente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IngredienteRepository extends MongoRepository<Ingrediente, String> {

    @Query(value = "{ 'activo': { $ne: false } }", fields = "{ '_id': 1, 'nombre': 1, 'cantidad': 1, 'fecha_elaboracion': 1 }")
    Page<IngredienteCatalogoDTO> findAllActivosProjected(Pageable pageable);

    @Query(value = "{ 'activo': { $ne: false }, 'nombre': { $regex: ?0, $options: 'i' } }",
           fields = "{ '_id': 1, 'nombre': 1, 'cantidad': 1, 'fecha_elaboracion': 1 }")
    Page<IngredienteCatalogoDTO> buscarPorNombre(String nombre, Pageable pageable);

    @Query("{ 'activo': { $ne: false }, 'cantidad': { $lt: ?0 } }")
    List<Ingrediente> findIngredientesStockBajo(Integer limite);

    @Query("{ 'activo': { $ne: false }, 'fecha_elaboracion': { $gte: ?0 } }")
    List<Ingrediente> findElaboradosDesde(LocalDateTime fecha);
}