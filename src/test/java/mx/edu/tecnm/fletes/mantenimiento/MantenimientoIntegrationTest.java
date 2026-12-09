package mx.edu.tecnm.fletes.mantenimiento;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class MantenimientoIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/mantenimientos";

    private String admin;
    private long unidadId;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
        Map<String, Object> unidad = new HashMap<>();
        unidad.put("numEconomico", "M-" + sufijo());
        unidad.put("placas", "MNT" + sufijo());
        unidad.put("marca", "International");
        unidad.put("modelo", "MV607");
        unidad.put("anio", 2019);
        unidad.put("tipo", "TORTON");
        unidad.put("capacidadKg", 12000);
        unidadId = crear("/api/v1/unidades", admin, unidad);
    }

    @Test
    void flujoCompletoActualizaElEstatusDeLaUnidad() throws Exception {
        long id = crear(URL, admin, mantenimiento(hoy().plusDays(2)));

        mvc.perform(post(URL + "/" + id + "/iniciar").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_PROCESO"))
                .andExpect(jsonPath("$.unidadEstatus").value("EN_MANTENIMIENTO"));

        postJson(URL + "/" + id + "/completar", admin, Map.of("kilometraje", 185400, "costo", 6850.50))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("COMPLETADO"))
                .andExpect(jsonPath("$.costo").value(6850.50))
                .andExpect(jsonPath("$.unidadEstatus").value("DISPONIBLE"));
    }

    @Test
    void noSePuedeCompletarDosVeces() throws Exception {
        long id = crear(URL, admin, mantenimiento(hoy()));
        Map<String, Object> registro = Map.of("kilometraje", 100000, "costo", 1200);
        postJson(URL + "/" + id + "/completar", admin, registro).andExpect(status().isOk());

        postJson(URL + "/" + id + "/completar", admin, registro)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No se puede completar un mantenimiento COMPLETADO"));
    }

    @Test
    void soloSeEliminaUnMantenimientoProgramado() throws Exception {
        long enProceso = crear(URL, admin, mantenimiento(hoy()));
        mvc.perform(post(URL + "/" + enProceso + "/iniciar").header(HttpHeaders.AUTHORIZATION, bearer(admin)));
        mvc.perform(delete(URL + "/" + enProceso).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isConflict());

        long programado = crear(URL, admin, mantenimiento(hoy().plusDays(20)));
        mvc.perform(delete(URL + "/" + programado).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
    }

    @Test
    void proximosIncluyeSoloLosDentroDelPlazo() throws Exception {
        long cercano = crear(URL, admin, mantenimiento(hoy().plusDays(3)));
        long lejano = crear(URL, admin, mantenimiento(hoy().plusDays(60)));

        mvc.perform(get(URL + "/proximos").param("dias", "7").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) cercano)))
                .andExpect(jsonPath("$[*].id", not(hasItem((int) lejano))));
    }

    @Test
    void despachadorNoGestionaMantenimientos() throws Exception {
        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("DISPATCHER"))))
                .andExpect(status().isForbidden());
    }

    private Map<String, Object> mantenimiento(LocalDate fecha) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("unidadId", unidadId);
        datos.put("tipo", "PREVENTIVO");
        datos.put("descripcion", "Cambio de aceite y filtros");
        datos.put("fechaProgramada", fecha.toString());
        return datos;
    }
}
