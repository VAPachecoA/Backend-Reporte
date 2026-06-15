package apireporte.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "estado_usuario")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EstadoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreUsuario;
    private String telefono;
    private String estado; // estoy_bien / evacuar
    private String mensaje;
    private Double latitud;
    private Double longitud;
    private String correoUsuario;
    private Long idReporte;
    private LocalDateTime fecha;
    private String direccion;
}