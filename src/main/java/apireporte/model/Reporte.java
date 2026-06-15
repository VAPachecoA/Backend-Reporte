package apireporte.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reporte")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Reporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "El tipo de incendio es obligatorio")
    private String tipoIncendio;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @NotNull(message = "La latitud es obligatoria")
    private Double latitud;

    @NotNull(message = "La longitud es obligatoria")
    private Double longitud;

    private LocalDateTime fechaReporte;

    // Estado: PENDIENTE, EN_ATENCION, CERRADO
    private String estado;

    private String correoUsuario;

    private String nivelGravedad;
}