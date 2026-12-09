package mx.edu.tecnm.fletes.factura;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class FacturaIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/facturas";
    private static final String UUID = "^[0-9A-F]{8}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{4}-[0-9A-F]{12}$";

    private Escenario e;
    private String contador;

    @BeforeEach
    void setUp() throws Exception {
        e = escenario();
        contador = tokenConRol("CONTADOR");
    }

    @Test
    void facturarServicioEntregadoCalculaIvaYLoMarcaFacturado() throws Exception {
        long servicio = servicioEntregado(e, 20);

        postJson(URL, contador, Map.of("servicioId", servicio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.folioFiscal", matchesPattern(UUID)))
                .andExpect(jsonPath("$.subtotal").value(4250.00))
                .andExpect(jsonPath("$.iva").value(680.00))
                .andExpect(jsonPath("$.total").value(4930.00))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        mvc.perform(get("/api/v1/servicios/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(contador)))
                .andExpect(jsonPath("$.servicio.estado").value("FACTURADO"));
    }

    @Test
    void noSeFacturaUnServicioSinEntregar() throws Exception {
        long servicio = servicioConfirmado(e, 21);
        postJson(URL, contador, Map.of("servicioId", servicio))
                .andExpect(status().isConflict());
    }

    @Test
    void unServicioSeFacturaUnaSolaVez() throws Exception {
        long servicio = servicioEntregado(e, 22);
        crear(URL, contador, Map.of("servicioId", servicio));
        postJson(URL, contador, Map.of("servicioId", servicio))
                .andExpect(status().isConflict());
    }

    @Test
    void transferenciaSinReferenciaDevuelve400() throws Exception {
        long factura = crear(URL, contador, Map.of("servicioId", servicioEntregado(e, 23)));
        postJson(URL + "/" + factura + "/pago", contador, Map.of("formaPago", "TRANSFERENCIA"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pagoMarcaLaFacturaPagadaUnaSolaVez() throws Exception {
        long factura = crear(URL, contador, Map.of("servicioId", servicioEntregado(e, 24)));
        postJson(URL + "/" + factura + "/pago", contador,
                Map.of("formaPago", "TRANSFERENCIA", "referencia", "SPEI 0045871236"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"))
                .andExpect(jsonPath("$.formaPago").value("TRANSFERENCIA"))
                .andExpect(jsonPath("$.fechaPago").exists());

        postJson(URL + "/" + factura + "/pago", contador, Map.of("formaPago", "EFECTIVO"))
                .andExpect(status().isConflict());
    }

    @Test
    void soloElContadorFactura() throws Exception {
        long servicio = servicioEntregado(e, 25);
        postJson(URL, e.despachador(), Map.of("servicioId", servicio))
                .andExpect(status().isForbidden());
    }
}
