package apireporte.repository;

import apireporte.model.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EstadoUsuarioRepository extends JpaRepository<EstadoUsuario, Long> {
    List<EstadoUsuario> findByIdReporte(Long idReporte);

    List<EstadoUsuario> findByCorreoUsuario(String correoUsuario);
}