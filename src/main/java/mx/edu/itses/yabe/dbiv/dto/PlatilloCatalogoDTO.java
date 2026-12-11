package mx.edu.itses.yabe.dbiv.dto;

public record PlatilloCatalogoDTO(
        String id,
        String nombre,
        String categoria,
        Double precio,
        Boolean disponible
) {}