package apireporte.service;

import apireporte.model.EstadoUsuario;
import apireporte.repository.EstadoUsuarioRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EstadoUsuarioService {

    private final EstadoUsuarioRepository repositorio;

    public EstadoUsuarioService(EstadoUsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public EstadoUsuario registrarEstado(EstadoUsuario estado) {
        estado.setFecha(LocalDateTime.now());
        return repositorio.save(estado);
    }

    public List<EstadoUsuario> obtenerPorReporte(Long idReporte) {
        return repositorio.findByIdReporte(idReporte);
    }

    public List<EstadoUsuario> obtenerTodos() {
        return repositorio.findAll();
    }
}