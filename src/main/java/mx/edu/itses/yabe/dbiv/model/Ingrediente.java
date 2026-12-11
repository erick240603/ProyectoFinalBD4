package mx.edu.itses.yabe.dbiv.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ingredientes")
public class Ingrediente {

    @Id
    private String id;

    @Indexed(unique = true)
    private String nombre;

    private Integer cantidad;

    @Field("fecha_elaboracion")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime fechaElaboracion;

    @Builder.Default
    private Boolean activo = true;

    @Field("fecha_eliminacion")
    private LocalDateTime fechaEliminacion;
}