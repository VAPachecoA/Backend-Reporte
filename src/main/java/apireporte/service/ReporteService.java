
package apireporte.service;

import apireporte.model.Reporte;
import apireporte.repository.ReporteRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    @Value("${apiuser.url}")
    private String apiUserUrl;

    @Value("${apihistorico.url}")
    private String apiHistoricoUrl;

    private final ReporteRepository repositorio;
    private final RestTemplate restTemplate;
    private final WhatsappService whatsappService;

    public ReporteService(ReporteRepository repositorio,
            RestTemplate restTemplate,
            WhatsappService whatsappService) {
        this.repositorio = repositorio;
        this.restTemplate = restTemplate;
        this.whatsappService = whatsappService;
    }

    public List<Reporte> listarReportes() {
        return repositorio.findAll();
    }

    public String guardarReporte(Reporte reporte) {
        reporte.setFechaReporte(LocalDateTime.now());
        reporte.setEstado("PENDIENTE");
        repositorio.save(reporte);

        // Llamada a apihistorico
        try {
            Map<String, Object> historial = new HashMap<>();
            historial.put("idReporteOrigen", reporte.getId());
            historial.put("tipoIncendio", reporte.getTipoIncendio());
            historial.put("latitud", reporte.getLatitud());
            historial.put("longitud", reporte.getLongitud());
            historial.put("fechaInicio", reporte.getFechaReporte().toString());
            historial.put("fechaCierre", reporte.getFechaReporte().plusHours(2).toString());
            historial.put("areaAfectada", 0.0);
            historial.put("nivelGravedad",
                    reporte.getNivelGravedad() != null ? reporte.getNivelGravedad() : "PENDIENTE");
            historial.put("correoUsuario", reporte.getCorreoUsuario());
            restTemplate.postForObject(apiHistoricoUrl, historial, String.class);
        } catch (Exception e) {
            System.err.println("No se pudo registrar en historial: " + e.getMessage());
        }

        // Enviar WhatsApp a admins
        try {
            String direccion = whatsappService.obtenerDireccion(reporte.getLatitud(), reporte.getLongitud());

            String mensaje = String.format(
                    "🔥 *ALERTA INCENDIO* 🔥\n\n" +
                            "📋 *Tipo:* %s\n" +
                            "⚠️ *Nivel:* %s\n" +
                            "📍 *Ubicación:* %s\n" +
                            "📝 *Descripción:* %s\n" +
                            "📞 *Reportado por:* %s\n" +
                            "🕐 *Hora:* %s\n\n" +
                            "Ingresa al sistema para más detalles.",
                    reporte.getTipoIncendio(),
                    reporte.getNivelGravedad() != null ? reporte.getNivelGravedad() : "No especificado",
                    direccion,
                    reporte.getDescripcion(),
                    reporte.getTelefono(),
                    reporte.getFechaReporte().toString());

            List<String> telefonos = obtenerTelefonosAdmins();
            for (String telefono : telefonos) {
                whatsappService.enviarAlerta(telefono, mensaje);
            }
        } catch (Exception e) {
            System.err.println("Error enviando alertas WhatsApp: " + e.getMessage());
        }

        return "Reporte guardado con id: " + reporte.getId();
    }

    public String eliminarReporte(Long id) {
        if (repositorio.findById(id).isPresent()) {
            repositorio.deleteById(id);
            return "Reporte eliminado con id: " + id;
        }
        return "No existe reporte con id: " + id;
    }

    public List<Reporte> listarReportesPorUsuario(String correo) {
        return repositorio.findByCorreoUsuario(correo);
    }

    public String cambiarEstado(Long id, String nuevoEstado) {
        return repositorio.findById(id).map(reporte -> {
            reporte.setEstado(nuevoEstado);
            repositorio.save(reporte);
            return "Estado actualizado a: " + nuevoEstado;
        }).orElse("No existe reporte con id: " + id);
    }

    private List<String> obtenerTelefonosAdmins() {
        try {
            ResponseEntity<List> response = restTemplate.getForEntity(
                    apiUserUrl + "/usuarios", List.class);
            List<Map<String, Object>> usuarios = response.getBody();
            if (usuarios == null)
                return List.of();
            return usuarios.stream()
                    .filter(u -> "ADMIN".equals(u.get("rol")))
                    .map(u -> (String) u.get("telefono"))
                    .filter(t -> t != null && !t.isBlank())
                    .collect(java.util.stream.Collectors.toList());
        } catch (Exception e) {
            System.err.println("Error obteniendo admins: " + e.getMessage());
            return List.of();
        }
    }
}