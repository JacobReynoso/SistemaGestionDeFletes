package mx.edu.tecnm.fletes.reporte;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

/**
 * Los servicios de este escenario se cargan a 300–303 días, un periodo que no
 * usa ninguna otra prueba, para que los conteos sean exactos.
 */
class ReporteIntegrationTest extends AbstractIntegrationTest {

    @Test
    void reportesDeServiciosIngresosYUsoDeUnidades() throws Exception {
        Escenario e = escenario();
        String contador = tokenConRol("CONTADOR");

        servicioConfirmado(e, 300);
        long entregado1 = servicioEntregado(e, 301);
        long entregado2 = servicioEntregado(e, 302);
        long cancelado = servicioConfirmado(e, 303);
        postJson("/api/v1/servicios/" + cancelado + "/cancelar", e.despachador(), Map.of("motivo", "Prueba de reporte"))
                .andExpect(status().isOk());

        long factura1 = crear("/api/v1/facturas", contador, Map.of("servicioId", entregado1));
        crear("/api/v1/facturas", contador, Map.of("servicioId", entregado2));
        postJson("/api/v1/facturas/" + factura1 + "/pago", contador, Map.of("formaPago", "EFECTIVO"))
                .andExpect(status().isOk());

        String desde = hoy().plusDays(300).toString();
        String hasta = hoy().plusDays(303).toString();

        mvc.perform(get("/api/v1/reportes/servicios").param("desde", desde).param("hasta", hasta)
                        .header(HttpHeaders.AUTHORIZATION, bearer(contador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.porEstado.CONFIRMADO").value(1))
                .andExpect(jsonPath("$.porEstado.FACTURADO").value(2))
                .andExpect(jsonPath("$.porEstado.CANCELADO").value(1))
                .andExpect(jsonPath("$.porEstado.EN_TRANSITO").value(0));

        String filtroUnidad = "$.unidades[?(@.unidadId == " + e.unidadId() + ")]";
        mvc.perform(get("/api/v1/reportes/uso-unidades").param("desde", desde).param("hasta", hasta)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin())))
                .andExpect(status().isOk())
                .andExpect(jsonPath(filtroUnidad + ".servicios", contains(2)))
                .andExpect(jsonPath(filtroUnidad + ".kilometros", contains(280.0)));

        // Las facturas se emiten hoy: periodo por defecto (mes en curso)
        String filtroCliente = "$.clientes[?(@.clienteId == " + e.clienteId() + ")]";
        mvc.perform(get("/api/v1/reportes/ingresos").header(HttpHeaders.AUTHORIZATION, bearer(contador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath(filtroCliente + ".facturas", contains(2)))
                .andExpect(jsonPath(filtroCliente + ".total", contains(9860.0)))
                .andExpect(jsonPath(filtroCliente + ".cobrado", contains(4930.0)))
                .andExpect(jsonPath(filtroCliente + ".pendiente", contains(4930.0)));
    }

    @Test
    void periodoInvertidoDevuelve400() throws Exception {
        mvc.perform(get("/api/v1/reportes/servicios").param("desde", "2026-12-31").param("hasta", "2026-12-01")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void despachadorNoConsultaReportes() throws Exception {
        mvc.perform(get("/api/v1/reportes/ingresos")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("DISPATCHER"))))
                .andExpect(status().isForbidden());
    }
}
