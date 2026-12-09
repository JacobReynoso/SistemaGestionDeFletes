package mx.edu.tecnm.fletes.servicio;

import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

/**
 * Cancelación (RF-13) y consulta pública por folio (RF-12).
 */
class CierreServicioIntegrationTest extends AbstractIntegrationTest {

    private Escenario e;

    @BeforeEach
    void setUp() throws Exception {
        e = escenario();
    }

    @Test
    void cancelarUnServicioAsignadoLiberaLaUnidadYElOperador() throws Exception {
        long servicio = servicioConfirmado(e, 12);
        postJson("/api/v1/servicios/" + servicio + "/asignar", e.despachador(),
                Map.of("unidadId", e.unidadId(), "operadorId", e.operadorId())).andExpect(status().isOk());

        postJson("/api/v1/servicios/" + servicio + "/cancelar", e.despachador(), Map.of("motivo", "El cliente pospuso el envío"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADO"))
                .andExpect(jsonPath("$.motivoCancelacion").value("El cliente pospuso el envío"));

        // Otro servicio a la misma hora ya puede usar la unidad y el operador
        long otro = servicioConfirmado(e, 12);
        postJson("/api/v1/servicios/" + otro + "/asignar", e.despachador(),
                Map.of("unidadId", e.unidadId(), "operadorId", e.operadorId())).andExpect(status().isOk());
    }

    @Test
    void cancelarPorIncidenciaRegresaLaUnidadADisponible() throws Exception {
        long servicio = servicioConfirmado(e, 13);
        asignarYSalir(e, servicio);
        postJson("/api/v1/servicios/" + servicio + "/seguimiento", e.despachador(), Map.of("evento", "INCIDENCIA",
                "ubicacion", "Sayula, Jal.", "descripcion", "Falla de motor, la unidad no puede continuar"))
                .andExpect(status().isCreated());

        postJson("/api/v1/servicios/" + servicio + "/cancelar", e.despachador(), Map.of("motivo", "Falla mecánica mayor"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/unidades/" + e.unidadId()).header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin())))
                .andExpect(jsonPath("$.estatus").value("DISPONIBLE"));
        mvc.perform(get("/api/v1/servicios/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(e.despachador())))
                .andExpect(jsonPath("$.seguimiento[-1].evento").value("CANCELACION"))
                .andExpect(jsonPath("$.seguimiento[-1].ubicacion").value("Sayula, Jal."));
    }

    @Test
    void noSeCancelaUnServicioEnTransito() throws Exception {
        long servicio = servicioConfirmado(e, 14);
        asignarYSalir(e, servicio);
        postJson("/api/v1/servicios/" + servicio + "/cancelar", e.despachador(), Map.of("motivo", "x"))
                .andExpect(status().isConflict());
    }

    @Test
    void cancelarSinMotivoDevuelve400() throws Exception {
        long servicio = servicioConfirmado(e, 15);
        postJson("/api/v1/servicios/" + servicio + "/cancelar", e.despachador(), Map.of("motivo", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consultaPublicaPorFolioSinTokenYSinDatosPersonales() throws Exception {
        long servicio = servicioEntregado(e, 16);
        String folio = json.readTree(mvc.perform(get("/api/v1/servicios/" + servicio)
                        .header(HttpHeaders.AUTHORIZATION, bearer(e.despachador())))
                .andReturn().getResponse().getContentAsString()).get("servicio").get("folio").asText();

        mvc.perform(get("/api/v1/publico/servicios/" + folio.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.folio").value(folio))
                .andExpect(jsonPath("$.estado").value("ENTREGADO"))
                .andExpect(jsonPath("$.historial[0].evento").value("SALIDA"))
                .andExpect(jsonPath("$", not(hasKey("cliente"))))
                .andExpect(jsonPath("$", not(hasKey("costoTotal"))))
                .andExpect(jsonPath("$", not(hasKey("recibidoPor"))))
                .andExpect(jsonPath("$.historial[0]", not(hasKey("registradoPor"))));
    }

    @Test
    void folioInexistenteDevuelve404() throws Exception {
        mvc.perform(get("/api/v1/publico/servicios/FL-1999-999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
