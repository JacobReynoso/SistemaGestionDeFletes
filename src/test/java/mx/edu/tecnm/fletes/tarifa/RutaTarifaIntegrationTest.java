package mx.edu.tecnm.fletes.tarifa;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class RutaTarifaIntegrationTest extends AbstractIntegrationTest {

    private String admin;
    private long rutaId;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
        rutaId = crear("/api/v1/rutas", admin, ruta("Ciudad Guzmán, Jal.", "Destino " + sufijo()));
    }

    @Test
    void rutaDuplicadaSinImportarMayusculasDevuelve409() throws Exception {
        String destino = "Manzanillo " + sufijo();
        crear("/api/v1/rutas", admin, ruta("Ciudad Guzmán, Jal.", destino));
        postJson("/api/v1/rutas", admin, ruta("CIUDAD GUZMÁN, JAL.", destino.toUpperCase()))
                .andExpect(status().isConflict());
    }

    @Test
    void origenIgualADestinoDevuelve409() throws Exception {
        postJson("/api/v1/rutas", admin, ruta("Sayula, Jal.", "sayula, jal."))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("El origen y el destino de la ruta deben ser distintos"));
    }

    @Test
    void tarifaVigenteEsLaMasRecienteQueNoSuperaLaFecha() throws Exception {
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "30.00", hoy().minusDays(30)));
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "35.00", hoy().minusDays(1)));
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "40.00", hoy().plusDays(30)));

        consultarVigente(null).andExpect(jsonPath("$.precioPorKm").value(35.00));
        consultarVigente(hoy().minusDays(10)).andExpect(jsonPath("$.precioPorKm").value(30.00));
        consultarVigente(hoy().plusDays(31)).andExpect(jsonPath("$.precioPorKm").value(40.00));
    }

    @Test
    void sinTarifaVigenteDevuelve404() throws Exception {
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "30.00", hoy().plusDays(5)));
        consultarVigente(hoy()).andExpect(status().isNotFound());
    }

    @Test
    void tarifaConMismaVigenciaDevuelve409() throws Exception {
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "30.00", hoy()));
        postJson("/api/v1/tarifas", admin, tarifa(rutaId, "32.00", hoy()))
                .andExpect(status().isConflict());
    }

    @Test
    void noSeRegistranTarifasEnRutaDesactivada() throws Exception {
        mvc.perform(delete("/api/v1/rutas/" + rutaId).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        postJson("/api/v1/tarifas", admin, tarifa(rutaId, "30.00", hoy()))
                .andExpect(status().isConflict());
    }

    @Test
    void despachadorConsultaRutasPeroNoTarifas() throws Exception {
        String despachador = tokenConRol("DISPATCHER");
        mvc.perform(get("/api/v1/rutas").header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/tarifas").header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(status().isForbidden());
    }

    private ResultActions consultarVigente(LocalDate fecha) throws Exception {
        var peticion = get("/api/v1/tarifas/vigente")
                .param("rutaId", String.valueOf(rutaId))
                .param("tipoUnidad", "TRACTOCAMION")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin));
        if (fecha != null) {
            peticion.param("fecha", fecha.toString());
        }
        return mvc.perform(peticion);
    }

    private static Map<String, Object> ruta(String origen, String destino) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("origen", origen);
        datos.put("destino", destino);
        datos.put("distanciaKm", 140);
        datos.put("tiempoEstimadoHoras", 2.5);
        return datos;
    }

    private static Map<String, Object> tarifa(long rutaId, String precioPorKm, LocalDate vigenteDesde) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("rutaId", rutaId);
        datos.put("tipoUnidad", "TRACTOCAMION");
        datos.put("precioPorKm", precioPorKm);
        datos.put("precioBase", "1500.00");
        datos.put("vigenteDesde", vigenteDesde.toString());
        return datos;
    }
}
