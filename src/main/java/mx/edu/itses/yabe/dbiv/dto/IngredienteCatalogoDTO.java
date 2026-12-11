package mx.edu.itses.yabe.dbiv.dto;

import org.springframework.data.mongodb.core.mapping.Field;
import java.time.LocalDateTime;

public record IngredienteCatalogoDTO(
        String id,
        String nombre,
        Integer cantidad,
        @Field("fecha_elaboracion") LocalDateTime fechaElaboracion
) {}