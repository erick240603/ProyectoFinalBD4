package mx.edu.itses.yabe.dbiv.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "platillos")
public class Platillo {

    @Id
    private String id;

    @TextIndexed(weight = 3)
    private String nombre;

    @TextIndexed(weight = 2)
    private String categoria;

    private Double precio;

    @Builder.Default
    private Boolean disponible = true;

    @Builder.Default
    private Boolean activo = true;

    @Field("fecha_eliminacion")
    private LocalDateTime fechaEliminacion;

    @Builder.Default
    private List<IngredientePlatillo> ingredientes = new ArrayList<>();

    @Builder.Default
    private List<ComentarioPlatillo> comentarios = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IngredientePlatillo {
        private String nombre;
        private Integer cantidad;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComentarioPlatillo {
        private String titulo;
        private String comentario;
        private LocalDateTime fecha;
    }
}