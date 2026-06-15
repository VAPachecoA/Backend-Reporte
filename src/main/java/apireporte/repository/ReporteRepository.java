package apireporte.repository;

import apireporte.model.Reporte;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {
    List<Reporte> findByCorreoUsuario(String correoUsuario);
}