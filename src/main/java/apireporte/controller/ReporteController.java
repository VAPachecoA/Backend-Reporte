package apireporte.controller;

import apireporte.model.Reporte;
import apireporte.service.ReporteService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/apireporte")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ReporteController {

    private final ReporteService service;

    @GetMapping("/reportes")
    public List<Reporte> listarReportes() {
        return service.listarReportes();
    }

    @PostMapping("/guardar")
    public String guardarReporte(@Valid @RequestBody Reporte reporte) {
        return service.guardarReporte(reporte);
    }

    @DeleteMapping("/eliminar/{id}")
    public String eliminarReporte(@PathVariable Long id) {
        return service.eliminarReporte(id);
    }

    @GetMapping("/reportes/usuario/{correo}")
    public List<Reporte> listarPorUsuario(@PathVariable String correo) {
        return service.listarReportesPorUsuario(correo);
    }

    @PutMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.cambiarEstado(id, body.get("estado"));
    }
}