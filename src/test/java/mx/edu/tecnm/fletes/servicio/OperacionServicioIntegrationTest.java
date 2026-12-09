package mx.edu.tecnm.fletes.servicio;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.ResultActions;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

/**
 * Escenario: ruta de 140 km (2.5 h) con tarifa TORTON, dos tortons (A y B) y dos
 * operadores con licencia vigente. Los servicios se cargan dentro de 10 días a
 * las 08:00 y su entrega estimada es a las 10:30.
 */
class OperacionServicioIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/servicios";

    private String admin;
    private String despachador;
    private long clienteId;
    private String destino;
    private long unidadA;
    private long unidadB;
    private long operador1;
    private long operador2;
    private LocalDateTime base;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
        despachador = tokenConRol("DISPATCHER");
        clienteId = crearCliente(admin);
        destino = "Colima " + sufijo();
        long rutaId = crear("/api/v1/rutas", admin, Map.of("origen", "Ciudad Guzmán, Jal.", "destino", destino,
                "distanciaKm", 140, "tiempoEstimadoHoras", 2.5));
        crear("/api/v1/tarifas", admin, Map.of("rutaId", rutaId, "tipoUnidad", "TORTON", "precioPorKm", "20.00",
                "precioBase", "1450.00", "vigenteDesde", hoy().minusDays(1).toString()));
        unidadA = crearUnidad("TORTON", 12000);
        unidadB = crearUnidad("TORTON", 12000);
        operador1 = crearOperador(hoy().plusYears(1));
        operador2 = crearOperador(hoy().plusYears(1));
        base = LocalDateTime.of(hoy().plusDays(10), LocalTime.of(8, 0));
    }

    @Test
    void asignarDejaElServicioAsignado() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ASIGNADO"))
                .andExpect(jsonPath("$.unidadId").value(unidadA))
                .andExpect(jsonPath("$.operadorId").value(operador1));
    }

    @Test
    void flujoCompletoConIncidenciaHastaLaEntrega() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1).andExpect(status().isOk());

        seguimiento(servicio, "SALIDA", null).andExpect(status().isCreated());
        mvc.perform(get(URL + "/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(jsonPath("$.servicio.estado").value("EN_TRANSITO"));
        estatusUnidad(unidadA).andExpect(jsonPath("$.estatus").value("EN_SERVICIO"));

        seguimiento(servicio, "EN_RUTA", null).andExpect(status().isCreated());
        seguimiento(servicio, "INCIDENCIA", "Ponchadura de llanta en la autopista")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.evento").value("INCIDENCIA"));
        mvc.perform(get(URL + "/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(jsonPath("$.servicio.estado").value("INCIDENCIA"));
        seguimiento(servicio, "EN_RUTA", null).andExpect(status().isConflict());
        seguimiento(servicio, "REANUDACION", "Llanta reemplazada").andExpect(status().isCreated());
        seguimiento(servicio, "LLEGADA", "Arribo al almacén del cliente").andExpect(status().isCreated());

        postJson(URL + "/" + servicio + "/entregar", despachador,
                Map.of("recibidoPor", "Andrea López", "evidenciaUrl", "https://evidencias.ufletsa.mx/fl/firma.jpg"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("ENTREGADO"))
                .andExpect(jsonPath("$.fechaEntregaReal").exists())
                .andExpect(jsonPath("$.recibidoPor").value("Andrea López"));
        estatusUnidad(unidadA).andExpect(jsonPath("$.estatus").value("DISPONIBLE"));

        mvc.perform(get(URL + "/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seguimiento[*].evento",
                        contains("SALIDA", "EN_RUTA", "INCIDENCIA", "REANUDACION", "LLEGADA", "ENTREGA")));
    }

    @Test
    void unidadConServicioQueSeCruzaDevuelve409() throws Exception {
        long primero = servicioConfirmado(base);
        long cruzado = servicioConfirmado(base.plusHours(1));
        long posterior = servicioConfirmado(base.plusHours(3));
        asignar(primero, unidadA, operador1).andExpect(status().isOk());

        asignar(cruzado, unidadA, operador2).andExpect(status().isConflict());
        asignar(posterior, unidadA, operador1).andExpect(status().isOk());
    }

    @Test
    void operadorConServicioQueSeCruzaDevuelve409() throws Exception {
        long primero = servicioConfirmado(base);
        long cruzado = servicioConfirmado(base.plusHours(2));
        asignar(primero, unidadA, operador1).andExpect(status().isOk());

        asignar(cruzado, unidadB, operador1).andExpect(status().isConflict());
    }

    @Test
    void licenciaQueVenceAntesDelServicioDevuelve409() throws Exception {
        long operadorPorVencer = crearOperador(hoy().plusDays(5));
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operadorPorVencer)
                .andExpect(status().isConflict());
    }

    @Test
    void unidadDeOtroTipoDevuelve409() throws Exception {
        long tracto = crearUnidad("TRACTOCAMION", 30000);
        long servicio = servicioConfirmado(base);
        asignar(servicio, tracto, operador1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", startsWith("El servicio se cotizó para TORTON")));
    }

    @Test
    void unidadConMantenimientoEnLaFechaDevuelve409() throws Exception {
        crear("/api/v1/mantenimientos", admin, Map.of("unidadId", unidadA, "tipo", "PREVENTIVO",
                "descripcion", "Afinación", "fechaProgramada", base.toLocalDate().toString()));
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1).andExpect(status().isConflict());
    }

    @Test
    void noSeEntregaSinIniciarElViaje() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1);
        postJson(URL + "/" + servicio + "/entregar", despachador, Map.of("recibidoPor", "Andrea López"))
                .andExpect(status().isConflict());
    }

    @Test
    void incidenciaSinDescripcionDevuelve400() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1);
        seguimiento(servicio, "SALIDA", null);
        seguimiento(servicio, "INCIDENCIA", null).andExpect(status().isBadRequest());
    }

    @Test
    void soloElOperadorAsignadoRegistraSeguimiento() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1);
        String chofer = tokenOperador(operador1);
        String otroChofer = tokenOperador(operador2);

        postJson(URL + "/" + servicio + "/seguimiento", chofer, Map.of("evento", "SALIDA", "ubicacion", "Ciudad Guzmán"))
                .andExpect(status().isCreated());
        postJson(URL + "/" + servicio + "/seguimiento", otroChofer, Map.of("evento", "EN_RUTA", "ubicacion", "Tonila"))
                .andExpect(status().isForbidden());
        postJson(URL + "/" + servicio + "/seguimiento", chofer, Map.of("evento", "EN_RUTA", "ubicacion", "Tonila",
                        "latitud", 19.42, "longitud", -103.53))
                .andExpect(status().isCreated());
    }

    @Test
    void clienteConsultaSuServicioConHistorial() throws Exception {
        long servicio = servicioConfirmado(base);
        mvc.perform(get(URL + "/" + servicio).header(HttpHeaders.AUTHORIZATION, bearer(tokenCliente(clienteId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicio.estado").value("CONFIRMADO"))
                .andExpect(jsonPath("$.seguimiento").isArray());
        mvc.perform(get(URL + "/" + servicio)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenCliente(crearCliente(admin)))))
                .andExpect(status().isForbidden());
    }

    @Test
    void disponibilidadExcluyeUnidadesOcupadas() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1);

        mvc.perform(get("/api/v1/unidades/disponibles")
                        .param("desde", base.plusHours(1).toString())
                        .param("hasta", base.plusHours(4).toString())
                        .param("tipo", "TORTON")
                        .header(HttpHeaders.AUTHORIZATION, bearer(despachador)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) unidadA))))
                .andExpect(jsonPath("$[*].id", hasItem((int) unidadB)));
    }

    @Test
    void eventoEntregaSoloLoRegistraElSistema() throws Exception {
        long servicio = servicioConfirmado(base);
        asignar(servicio, unidadA, operador1);
        seguimiento(servicio, "SALIDA", null);
        seguimiento(servicio, "ENTREGA", null).andExpect(status().isBadRequest());
    }

    @Test
    void postServiciosCreaElServicioDesdeUnaCotizacion() throws Exception {
        long cotizacion = crear("/api/v1/cotizaciones", despachador, Map.of("clienteId", clienteId,
                "origen", "Ciudad Guzmán, Jal.", "destino", destino, "pesoKg", 8500, "tipoCarga", "GENERAL"));
        postJson(URL, despachador, Map.of("cotizacionId", cotizacion, "fechaCarga", base.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"))
                .andExpect(jsonPath("$.cotizacionId").value(cotizacion));
    }

    // ---------------------------------------------------------------- utilidades

    private long servicioConfirmado(LocalDateTime carga) throws Exception {
        long cotizacion = crear("/api/v1/cotizaciones", despachador, Map.of("clienteId", clienteId,
                "origen", "Ciudad Guzmán, Jal.", "destino", destino, "pesoKg", 8500, "tipoCarga", "AGRICOLA",
                "tipoUnidad", "TORTON"));
        String respuesta = postJson("/api/v1/cotizaciones/" + cotizacion + "/confirmar", despachador,
                        Map.of("fechaCarga", carga.toString()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    private ResultActions asignar(long servicio, long unidad, long operador) throws Exception {
        return postJson(URL + "/" + servicio + "/asignar", despachador,
                Map.of("unidadId", unidad, "operadorId", operador));
    }

    private ResultActions seguimiento(long servicio, String evento, String descripcion) throws Exception {
        Map<String, Object> datos = new HashMap<>();
        datos.put("evento", evento);
        datos.put("ubicacion", "Autopista Guadalajara-Colima km 120");
        datos.put("descripcion", descripcion);
        return postJson(URL + "/" + servicio + "/seguimiento", despachador, datos);
    }

    private ResultActions estatusUnidad(long unidad) throws Exception {
        return mvc.perform(get("/api/v1/unidades/" + unidad).header(HttpHeaders.AUTHORIZATION, bearer(admin)));
    }

    private long crearUnidad(String tipo, int capacidad) throws Exception {
        return crear("/api/v1/unidades", admin, Map.of("numEconomico", "S-" + sufijo(), "placas", "SRV" + sufijo(),
                "marca", "International", "modelo", "MV607", "anio", 2021, "tipo", tipo, "capacidadKg", capacidad));
    }

    private long crearOperador(LocalDate vigencia) throws Exception {
        return crear("/api/v1/operadores", admin, Map.of("nombre", "Operador " + sufijo(),
                "licenciaNumero", "LS" + sufijo(), "licenciaTipo", "C", "licenciaVigencia", vigencia.toString()));
    }

    private String tokenOperador(long operadorId) throws Exception {
        String email = "chofer." + sufijo() + "@ufletsa.com.mx";
        postJson("/api/v1/auth/registro", admin,
                Map.of("email", email, "password", "Chofer123!", "rol", "OPERADOR", "operadorId", operadorId))
                .andExpect(status().isCreated());
        return login(email, "Chofer123!");
    }
}
