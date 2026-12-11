package mx.edu.itses.yabe.dbiv.dto;

public record EmpleadoCatalogoDTO(
        String id,
        String nombre,
        String rol,
        Double salario,
        String turno
) {}