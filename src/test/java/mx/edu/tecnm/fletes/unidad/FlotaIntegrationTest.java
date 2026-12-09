package mx.edu.tecnm.fletes.unidad;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class FlotaIntegrationTest extends AbstractIntegrationTest {

    private String admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
    }

    @Test
    void registrarUnidadNormalizaYQuedaDisponible() throws Exception {
        Map<String, Object> datos = unidad("TRACTOCAMION");
        datos.put("placas", "jal" + sufijo());
        postJson("/api/v1/unidades", tokenConRol("DISPATCHER"), datos)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placas").value(datos.get("placas").toString().toUpperCase()))
                .andExpect(jsonPath("$.estatus").value("DISPONIBLE"));
    }

    @Test
    void placasDuplicadasDevuelven409() throws Exception {
        Map<String, Object> primera = unidad("TORTON");
        crear("/api/v1/unidades", admin, primera);
        Map<String, Object> segunda = unidad("TORTON");
        segunda.put("placas", primera.get("placas"));
        postJson("/api/v1/unidades", admin, segunda)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe una unidad con las placas " + primera.get("placas")));
    }

    @Test
    void listarConYSinFiltros() throws Exception {
        crear("/api/v1/unidades", admin, unidad("RABON"));
        mvc.perform(get("/api/v1/unidades").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").isNumber());
        mvc.perform(get("/api/v1/unidades").param("tipo", "RABON").param("estatus", "DISPONIBLE")
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tipo").value("RABON"));
    }

    @Test
    void contadorNoPuedeGestionarUnidades() throws Exception {
        mvc.perform(get("/api/v1/unidades").header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("CONTADOR"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void remolqueSeAsignaAUnTractocamion() throws Exception {
        long tracto = crear("/api/v1/unidades", admin, unidad("TRACTOCAMION"));
        postJson("/api/v1/remolques", admin, remolque(tracto))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.unidadId").value(tracto))
                .andExpect(jsonPath("$.tipo").value("REFRIGERADA"));
    }

    @Test
    void remolqueNoSeAsignaAUnTorton() throws Exception {
        long torton = crear("/api/v1/unidades", admin, unidad("TORTON"));
        postJson("/api/v1/remolques", admin, remolque(torton))
                .andExpect(status().isConflict());
    }

    @Test
    void tractocamionNoArrastraDosRemolques() throws Exception {
        long tracto = crear("/api/v1/unidades", admin, unidad("TRACTOCAMION"));
        crear("/api/v1/remolques", admin, remolque(tracto));
        postJson("/api/v1/remolques", admin, remolque(tracto))
                .andExpect(status().isConflict());
    }

    @Test
    void bajaDeUnidadLiberaSuRemolque() throws Exception {
        long tracto = crear("/api/v1/unidades", admin, unidad("TRACTOCAMION"));
        long remolque = crear("/api/v1/remolques", admin, remolque(tracto));

        mvc.perform(delete("/api/v1/unidades/" + tracto).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/unidades/" + tracto).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(jsonPath("$.estatus").value("BAJA"));
        mvc.perform(get("/api/v1/remolques/" + remolque).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(jsonPath("$.unidadId").doesNotExist());
    }

    @Test
    void despachadorNoGestionaRemolques() throws Exception {
        mvc.perform(get("/api/v1/remolques").header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("DISPATCHER"))))
                .andExpect(status().isForbidden());
    }

    private static Map<String, Object> unidad(String tipo) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("numEconomico", "U-" + sufijo());
        datos.put("placas", "JAL" + sufijo());
        datos.put("marca", "Kenworth");
        datos.put("modelo", "T680");
        datos.put("anio", 2021);
        datos.put("tipo", tipo);
        datos.put("capacidadKg", switch (tipo) {
            case "TRACTOCAMION" -> 30000;
            case "TORTON" -> 14000;
            case "RABON" -> 8000;
            default -> 3000;
        });
        return datos;
    }

    private static Map<String, Object> remolque(Long unidadId) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("numEconomico", "R-" + sufijo());
        datos.put("placas", "REM" + sufijo());
        datos.put("tipo", "REFRIGERADA");
        datos.put("capacidadKg", 28000);
        datos.put("unidadId", unidadId);
        return datos;
    }
}
