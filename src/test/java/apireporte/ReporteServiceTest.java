package apireporte;

import apireporte.model.Reporte;
import apireporte.repository.ReporteRepository;
import apireporte.service.ReporteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ReporteServiceTest {

    @Mock
    private ReporteRepository repositorio;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ReporteService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void guardarReporte_datosValidos_debeRetornarMensajeExito() {

        Reporte reporte = new Reporte();
        reporte.setNombre("Juan Perez");
        reporte.setTelefono("+56912345678");
        reporte.setTipoIncendio("Forestal - Pino");
        reporte.setDescripcion("Incendio en sector La Montana");
        reporte.setLatitud(-33.4489);
        reporte.setLongitud(-70.6693);

        when(repositorio.save(any()))
                .thenReturn(reporte);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("Historial guardado");

        String resultado = service.guardarReporte(reporte);

        assertTrue(resultado.contains("Reporte guardado"),
                "Deberia confirmar que el reporte fue guardado");

        verify(repositorio).save(any());
    }

    @Test
    void listarReportes_conDatos_debeRetornarListaCompleta() {
        Reporte r1 = new Reporte();
        r1.setNombre("Juan Perez");
        r1.setTelefono("+56912345678");
        r1.setTipoIncendio("Forestal - Pino");
        r1.setDescripcion("Incendio en sector La Montana");
        r1.setLatitud(-33.4489);
        r1.setLongitud(-70.6693);

        Reporte r2 = new Reporte();
        r2.setNombre("Maria Lopez");
        r2.setTelefono("+56987654321");
        r2.setTipoIncendio("Electrico");
        r2.setDescripcion("Incendio en instalacion electrica");
        r2.setLatitud(-33.4500);
        r2.setLongitud(-70.6700);

        when(repositorio.findAll())
                .thenReturn(Arrays.asList(r1, r2));

        List<Reporte> resultado = service.listarReportes();

        assertEquals(2, resultado.size(),
                "Deberia retornar 2 reportes");

        assertEquals("Forestal - Pino", resultado.get(0).getTipoIncendio(),
                "El primer reporte deberia ser Forestal - Pino");

        assertEquals("Maria Lopez", resultado.get(1).getNombre(),
                "El segundo reporte deberia ser de Maria Lopez");

        verify(repositorio, times(1)).findAll();
    }
}