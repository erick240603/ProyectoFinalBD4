package mx.edu.itses.yabe.dbiv.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.IngredienteCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Ingrediente;
import mx.edu.itses.yabe.dbiv.repository.IngredienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IngredienteService {

    private final IngredienteRepository ingredienteRepository;

    public Page<IngredienteCatalogoDTO> listarPaginado(String filtro, Pageable pageable) {
        if (filtro != null && !filtro.isBlank()) {
            return ingredienteRepository.buscarPorNombre(filtro.trim(), pageable);
        }
        return ingredienteRepository.findAllActivosProjected(pageable);
    }

    public List<Ingrediente> listarTodosActivos() {
        return ingredienteRepository.findAll().stream()
                .filter(i -> i.getActivo() == null || i.getActivo())
                .toList();
    }

    public List<Ingrediente> listarStockBajo(int limite) {
        return ingredienteRepository.findIngredientesStockBajo(limite);
    }

    public Optional<Ingrediente> buscarPorId(String id) {
        return ingredienteRepository.findById(id);
    }

    public Ingrediente guardar(Ingrediente ingrediente) {
        if (ingrediente.getId() != null && ingrediente.getId().isBlank()) {
            ingrediente.setId(null);
        }
        if (ingrediente.getActivo() == null) {
            ingrediente.setActivo(true);
        }
        if (ingrediente.getFechaElaboracion() == null) {
            ingrediente.setFechaElaboracion(LocalDateTime.now());
        }
        return ingredienteRepository.save(ingrediente);
    }

    public void eliminarLogico(String id) {
        ingredienteRepository.findById(id).ifPresent(ing -> {
            ing.setActivo(false);
            ing.setFechaEliminacion(LocalDateTime.now());
            ingredienteRepository.save(ing);
        });
    }
}