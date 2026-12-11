package mx.edu.itses.yabe.dbiv.dto;

public record CategoriaReporteDTO(
        String categoria,
        Long totalPlatillos,
        Double precioPromedio,
        Double precioMaximo
) {}