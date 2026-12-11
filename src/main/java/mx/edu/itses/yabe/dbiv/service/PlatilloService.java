package mx.edu.itses.yabe.dbiv.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.CategoriaReporteDTO;
import mx.edu.itses.yabe.dbiv.dto.PlatilloCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Platillo;
import mx.edu.itses.yabe.dbiv.repository.PlatilloRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlatilloService {

    private final PlatilloRepository platilloRepository;
    private final MongoTemplate mongoTemplate;

    public Page<PlatilloCatalogoDTO> listarPaginado(String filtro, Pageable pageable) {
        if (filtro != null && !filtro.isBlank()) {
            return platilloRepository.buscarPorTextoRegex(filtro.trim(), pageable);
        }
        return platilloRepository.findAllActivosProjected(pageable);
    }

    public Optional<Platillo> buscarPorId(String id) {
        return platilloRepository.findById(id);
    }

    public Platillo guardar(Platillo platillo) {
        if (platillo.getActivo() == null) platillo.setActivo(true);
        if (platillo.getDisponible() == null) platillo.setDisponible(true);
        if (platillo.getIngredientes() == null) platillo.setIngredientes(new ArrayList<>());
        if (platillo.getComentarios() == null) platillo.setComentarios(new ArrayList<>());

        if (platillo.getId() != null && !platillo.getId().isBlank()) {
            platilloRepository.findById(platillo.getId()).ifPresent(existente -> {
                if (platillo.getIngredientes().isEmpty()) {
                    platillo.setIngredientes(existente.getIngredientes());
                }
                if (platillo.getComentarios().isEmpty()) {
                    platillo.setComentarios(existente.getComentarios());
                }
            });
        } else {
            platillo.setId(null);
        }
        return platilloRepository.save(platillo);
    }

    public void agregarIngredienteAPlatillo(String platilloId, String nombreIngrediente, Integer cantidad) {
        platilloRepository.findById(platilloId).ifPresent(platillo -> {
            if (platillo.getIngredientes() == null) {
                platillo.setIngredientes(new ArrayList<>());
            }
            platillo.getIngredientes().add(new Platillo.IngredientePlatillo(nombreIngrediente, cantidad));
            platilloRepository.save(platillo);
        });
    }

    public void agregarComentario(String platilloId, String titulo, String comentario) {
        platilloRepository.findById(platilloId).ifPresent(platillo -> {
            if (platillo.getComentarios() == null) {
                platillo.setComentarios(new ArrayList<>());
            }
            platillo.getComentarios().add(
                    new Platillo.ComentarioPlatillo(titulo, comentario, LocalDateTime.now())
            );
            platilloRepository.save(platillo);
        });
    }

    public void eliminarLogico(String id) {
        platilloRepository.findById(id).ifPresent(platillo -> {
            platillo.setActivo(false);
            platillo.setDisponible(false);
            platillo.setFechaEliminacion(LocalDateTime.now());
            platilloRepository.save(platillo);
        });
    }

    public List<CategoriaReporteDTO> obtenerEstadisticasPorCategoria() {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("activo").ne(false)),
                Aggregation.group("categoria")
                        .count().as("totalPlatillos")
                        .avg("precio").as("precioPromedio")
                        .max("precio").as("precioMaximo"),
                Aggregation.project("totalPlatillos", "precioPromedio", "precioMaximo")
                        .and("_id").as("categoria"),
                Aggregation.sort(Sort.Direction.DESC, "totalPlatillos")
        );

        AggregationResults<CategoriaReporteDTO> results = mongoTemplate.aggregate(
                aggregation, "platillos", CategoriaReporteDTO.class
        );
        return results.getMappedResults();
    }
}