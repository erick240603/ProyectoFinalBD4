package mx.edu.itses.yabe.dbiv.repository;

import mx.edu.itses.yabe.dbiv.dto.EmpleadoCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Empleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends MongoRepository<Empleado, String> {

    @Query(value = "{ 'activo': true }", fields = "{ '_id': 1, 'nombre': 1, 'rol': 1, 'salario': 1, 'turno': 1 }")
    Page<EmpleadoCatalogoDTO> findAllActivosProjected(Pageable pageable);

    @Query(value = "{ 'activo': true, $or: [ { 'nombre': { $regex: ?0, $options: 'i' } }, { 'rol': { $regex: ?0, $options: 'i' } }, { 'turno': { $regex: ?0, $options: 'i' } } ] }",
           fields = "{ '_id': 1, 'nombre': 1, 'rol': 1, 'salario': 1, 'turno': 1 }")
    Page<EmpleadoCatalogoDTO> buscarEmpleados(String texto, Pageable pageable);
}