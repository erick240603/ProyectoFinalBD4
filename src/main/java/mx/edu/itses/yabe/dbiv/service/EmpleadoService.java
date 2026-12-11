package mx.edu.itses.yabe.dbiv.service;

import lombok.RequiredArgsConstructor;
import mx.edu.itses.yabe.dbiv.dto.EmpleadoCatalogoDTO;
import mx.edu.itses.yabe.dbiv.model.Empleado;
import mx.edu.itses.yabe.dbiv.repository.EmpleadoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;

    public Page<EmpleadoCatalogoDTO> listarPaginado(String filtro, Pageable pageable) {
        if (filtro != null && !filtro.isBlank()) {
            return empleadoRepository.buscarEmpleados(filtro.trim(), pageable);
        }
        return empleadoRepository.findAllActivosProjected(pageable);
    }

    public Optional<Empleado> buscarPorId(String id) {
        return empleadoRepository.findById(id);
    }

    public Empleado guardar(Empleado empleado) {
        if (empleado.getId() != null && empleado.getId().isBlank()) {
            empleado.setId(null);
        }
        if (empleado.getActivo() == null) {
            empleado.setActivo(true);
        }
        if (empleado.getFechaIngreso() == null) {
            empleado.setFechaIngreso(LocalDateTime.now());
        }
        return empleadoRepository.save(empleado);
    }

    public void eliminarLogico(String id) {
        empleadoRepository.findById(id).ifPresent(emp -> {
            emp.setActivo(false);
            emp.setFechaEliminacion(LocalDateTime.now());
            empleadoRepository.save(emp);
        });
    }
}