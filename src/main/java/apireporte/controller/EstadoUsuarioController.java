package apireporte.controller;

import apireporte.model.EstadoUsuario;
import apireporte.service.EstadoUsuarioService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/apireporte/estoy-bien")
@CrossOrigin(origins = "http://localhost:5173")
public class EstadoUsuarioController {

    private final EstadoUsuarioService service;

    public EstadoUsuarioController(EstadoUsuarioService service) {
        this.service = service;
    }

    @PostMapping("/guardar")
    public EstadoUsuario guardar(@RequestBody EstadoUsuario estado) {
        return service.registrarEstado(estado);
    }

    @GetMapping("/reporte/{idReporte}")
    public List<EstadoUsuario> obtenerPorReporte(@PathVariable Long idReporte) {
        return service.obtenerPorReporte(idReporte);
    }

    @GetMapping("/todos")
    public List<EstadoUsuario> obtenerTodos() {
        return service.obtenerTodos();
    }
}