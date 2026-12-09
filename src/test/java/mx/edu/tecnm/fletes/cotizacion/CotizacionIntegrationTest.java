package mx.edu.tecnm.fletes.cotizacion;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class CotizacionIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/cotizaciones";
    private static final String ORIGEN = "Ciudad Guzmán, Jal.";

    private String admin;
    private String despachador;
    private long clienteId;
    private String destino;

    /**
     * Escenario: ruta de 140 km y 2.5 h con tarifa TORTON (1,450 + 20/km) y
     * TRACTOCAMION (2,500 + 30/km); un torton de 12 t y un tractocamión de 30 t.
     */
    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
        despachador = tokenConRol("DISPATCHER");
        clienteId = crearCliente(admin);
        destino = "Guadalajara " + sufijo();
        long rutaId = crear("/api/v1/rutas", admin,
                Map.of("origen", ORIGEN, "destino", destino, "distanciaKm", 140, "tiempoEstimadoHoras", 2.5));
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "TORTON", "20.00", "1450.00"));
        crear("/api/v1/tarifas", admin, tarifa(rutaId, "TRACTOCAMION", "30.00", "2500.00"));
        crear("/api/v1/unidades", admin, unidad("TORTON", 12000));
        crear("/api/v1/unidades", admin, unidad("TRACTOCAMION", 30000));
    }

    @Test
    void cotizaConElTipoDeUnidadMasPequenoConCapacidadYTarifa() throws Exception {
        postJson(URL, despachador, solicitud(clienteId, 8500))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.folio", matchesPattern("^COT-\\d{4}-\\d{3,}$")))
                .andExpect(jsonPath("$.tipoUnidad").value("TORTON"))
                .andExpect(jsonPath("$.monto").value(4250.00))
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));
    }

    @Test
    void cargaPesadaSeCotizaEnTractocamion() throws Exception {
        postJson(URL, despachador, solicitud(clienteId, 25000))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoUnidad").value("TRACTOCAMION"))
                .andExpect(jsonPath("$.monto").value(6700.00));
    }

    @Test
    void pesoSinCapacidadEnLaFlotaDevuelve409() throws Exception {
        postJson(URL, despachador, solicitud(clienteId, 40000))
                .andExpect(status().isConflict());
    }

    @Test
    void tipoDeUnidadSinTarifaEnLaRutaDevuelve409() throws Exception {
        Map<String, Object> datos = solicitud(clienteId, 1000);
        datos.put("tipoUnidad", "PICKUP");
        crear("/api/v1/unidades", admin, unidad("PICKUP", 3000));
        postJson(URL, despachador, datos)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("No hay tarifa vigente para unidades PICKUP en la ruta solicitada"));
    }

    @Test
    void rutaInexistenteDevuelve404() throws Exception {
        Map<String, Object> datos = solicitud(clienteId, 1000);
        datos.put("destino", "Ciudad sin ruta");
        postJson(URL, despachador, datos).andExpect(status().isNotFound());
    }

    @Test
    void despachadorDebeIndicarElCliente() throws Exception {
        Map<String, Object> datos = solicitud(clienteId, 1000);
        datos.remove("clienteId");
        postJson(URL, despachador, datos)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("clienteId es obligatorio cuando cotiza el despachador"));
    }

    @Test
    void clienteCotizaASuNombreYSoloVeSuHistorial() throws Exception {
        String cliente = tokenCliente(clienteId);
        Map<String, Object> datos = solicitud(clienteId, 5000);
        datos.remove("clienteId");
        postJson(URL, cliente, datos)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(clienteId));

        long otraCotizacion = crear(URL, despachador, solicitud(crearCliente(admin), 5000));

        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, bearer(cliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].clienteId", everyItem(is((int) clienteId))));
        mvc.perform(get(URL + "/" + otraCotizacion).header(HttpHeaders.AUTHORIZATION, bearer(cliente)))
                .andExpect(status().isForbidden());
    }

    @Test
    void confirmarCreaElServicioYCalculaLaEntregaEstimada() throws Exception {
        long id = crear(URL, despachador, solicitud(clienteId, 8500));
        LocalDateTime carga = LocalDateTime.now(ZoneId.of("America/Mexico_City")).plusDays(2)
                .truncatedTo(ChronoUnit.HOURS);
        String entregaEsperada = carga.plusMinutes(150).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        postJson(URL + "/" + id + "/confirmar", despachador, Map.of("fechaCarga", carga.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.folio", matchesPattern("^FL-\\d{4}-\\d{3,}$")))
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"))
                .andExpect(jsonPath("$.costoTotal").value(4250.00))
                .andExpect(jsonPath("$.fechaEntregaEstimada", startsWith(entregaEsperada)));

        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));
        postJson(URL + "/" + id + "/confirmar", despachador, Map.of("fechaCarga", carga.toString()))
                .andExpect(status().isConflict());
    }

    @Test
    void fechaDeCargaPasadaDevuelve400() throws Exception {
        long id = crear(URL, despachador, solicitud(clienteId, 8500));
        String ayer = LocalDateTime.now(ZoneId.of("America/Mexico_City")).minusDays(1).toString();
        postJson(URL + "/" + id + "/confirmar", despachador, Map.of("fechaCarga", ayer))
                .andExpect(status().isBadRequest());
    }

    @Test
    void clienteNoPuedeConfirmar() throws Exception {
        long id = crear(URL, despachador, solicitud(clienteId, 8500));
        String carga = LocalDateTime.now().plusDays(3).toString();
        postJson(URL + "/" + id + "/confirmar", tokenCliente(clienteId), Map.of("fechaCarga", carga))
                .andExpect(status().isForbidden());
    }

    @Test
    void cotizacionCanceladaNoSePuedeConfirmar() throws Exception {
        long id = crear(URL, despachador, solicitud(clienteId, 8500));
        mvc.perform(post(URL + "/" + id + "/cancelar").header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));
        String carga = LocalDateTime.now().plusDays(3).toString();
        postJson(URL + "/" + id + "/confirmar", despachador, Map.of("fechaCarga", carga))
                .andExpect(status().isConflict());
    }

    private Map<String, Object> solicitud(long cliente, int pesoKg) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("clienteId", cliente);
        datos.put("origen", ORIGEN);
        datos.put("destino", destino);
        datos.put("pesoKg", pesoKg);
        datos.put("tipoCarga", "AGRICOLA");
        return datos;
    }

    private Map<String, Object> tarifa(long rutaId, String tipo, String porKm, String base) {
        return Map.of("rutaId", rutaId, "tipoUnidad", tipo, "precioPorKm", porKm, "precioBase", base,
                "vigenteDesde", hoy().minusDays(1).toString());
    }

    private static Map<String, Object> unidad(String tipo, int capacidad) {
        return Map.of("numEconomico", "C-" + sufijo(), "placas", "COT" + sufijo(), "marca", "Freightliner",
                "modelo", "M2", "anio", 2022, "tipo", tipo, "capacidadKg", capacidad);
    }
}
