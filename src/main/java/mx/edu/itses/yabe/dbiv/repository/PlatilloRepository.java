package mx.edu.itses.yabe.dbiv.repository;

import mx.edu.itses.yabe.dbiv.dto.PlatilloCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Platillo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlatilloRepository extends MongoRepository<Platillo, String> {

    @Query(value = "{ 'activo': { $ne: false } }", fields = "{ '_id': 1, 'nombre': 1, 'categoria': 1, 'precio': 1, 'disponible': 1 }")
    Page<PlatilloCatalogoDTO> findAllActivosProjected(Pageable pageable);

    @Query(value = "{ 'activo': { $ne: false }, $or: [ { 'nombre': { $regex: ?0, $options: 'i' } }, { 'categoria': { $regex: ?0, $options: 'i' } } ] }",
           fields = "{ '_id': 1, 'nombre': 1, 'categoria': 1, 'precio': 1, 'disponible': 1 }")
    Page<PlatilloCatalogoDTO> buscarPorTextoRegex(String texto, Pageable pageable);

    @Query("{ 'activo': { $ne: false }, 'categoria': ?0, 'disponible': ?1 }")
    List<Platillo> findByCategoriaYDisponibilidad(String categoria, Boolean disponible);

    Page<Platillo> findAllBy(TextCriteria criteria, Pageable pageable);
}