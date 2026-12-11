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
@Document(collection = "empleados")
public class Empleado {

    @Id
    private String id;

    private String nombre;
    private String rol;
    private Double salario;

    @Indexed(unique = true)
    private String telefono;

    private String turno;

    @Builder.Default
    private Boolean activo = true;

    @Field("fecha_ingreso")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime fechaIngreso;

    @Field("fecha_eliminacion")
    private LocalDateTime fechaEliminacion;
}