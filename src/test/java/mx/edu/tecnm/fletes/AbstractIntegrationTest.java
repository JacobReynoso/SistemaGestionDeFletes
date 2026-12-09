package mx.edu.tecnm.fletes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Base de las pruebas de integración: un único PostgreSQL 16 (Testcontainers)
 * compartido por todas las clases y MockMvc con los filtros de seguridad reales.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractIntegrationTest {

    protected static final String ADMIN_EMAIL = "admin@ufletsa.com.mx";
    protected static final String ADMIN_PASSWORD = "Admin123!";

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    protected String login(String email, String password) throws Exception {
        MvcResult resultado = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(resultado.getResponse().getContentAsString()).get("token").asText();
    }

    protected String tokenAdmin() throws Exception {
        return login(ADMIN_EMAIL, ADMIN_PASSWORD);
    }

    /** Registra un usuario con el rol indicado y devuelve su token. */
    protected String tokenConRol(String rol) throws Exception {
        String email = rol.toLowerCase() + "." + sufijo() + "@ufletsa.com.mx";
        mvc.perform(post("/api/v1/auth/registro")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", "Prueba123!", "rol", rol))))
                .andExpect(status().isCreated());
        return login(email, "Prueba123!");
    }

    /** POST con cuerpo JSON y token. */
    protected ResultActions postJson(String url, String token, Object cuerpo) throws Exception {
        return mvc.perform(post(url)
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(cuerpo)));
    }

    /** Crea un recurso (esperando 201) y devuelve su id. */
    protected long crear(String url, String token, Object cuerpo) throws Exception {
        String respuesta = postJson(url, token, cuerpo)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    /** Fecha actual en la zona horaria de la empresa (la misma que usa la aplicación). */
    protected static LocalDate hoy() {
        return LocalDate.now(ZoneId.of("America/Mexico_City"));
    }

    /** Registra un usuario CLIENTE ligado al cliente indicado y devuelve su token. */
    protected String tokenCliente(long clienteId) throws Exception {
        String email = "cliente." + sufijo() + "@correo.mx";
        mvc.perform(post("/api/v1/auth/registro")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                Map.of("email", email, "password", "Prueba123!", "rol", "CLIENTE", "clienteId", clienteId))))
                .andExpect(status().isCreated());
        return login(email, "Prueba123!");
    }

    /** Registra un cliente empresa con RFC único y devuelve su id. */
    protected long crearCliente(String token) throws Exception {
        return crear("/api/v1/clientes", token, Map.of("razonSocial", "Cliente de prueba " + sufijo(),
                "rfc", "CLP" + sufijo() + "AB1", "tipo", "EMPRESA"));
    }

    /**
     * Escenario operativo: cliente, ruta de 140 km (2.5 h) con tarifa TORTON
     * (1,450 + 20/km = 4,250.00), un torton de 12 t y un operador con licencia vigente.
     */
    protected record Escenario(String despachador, long clienteId, String destino, long unidadId, long operadorId) {
    }

    protected Escenario escenario() throws Exception {
        String admin = tokenAdmin();
        String despachador = tokenConRol("DISPATCHER");
        long clienteId = crearCliente(admin);
        String destino = "Destino " + sufijo();
        long rutaId = crear("/api/v1/rutas", admin, Map.of("origen", "Ciudad Guzmán, Jal.", "destino", destino,
                "distanciaKm", 140, "tiempoEstimadoHoras", 2.5));
        crear("/api/v1/tarifas", admin, Map.of("rutaId", rutaId, "tipoUnidad", "TORTON", "precioPorKm", "20.00",
                "precioBase", "1450.00", "vigenteDesde", hoy().minusDays(1).toString()));
        long unidadId = crear("/api/v1/unidades", admin, Map.of("numEconomico", "E-" + sufijo(),
                "placas", "ESC" + sufijo(), "marca", "International", "modelo", "MV607", "anio", 2021,
                "tipo", "TORTON", "capacidadKg", 12000));
        long operadorId = crear("/api/v1/operadores", admin, Map.of("nombre", "Operador " + sufijo(),
                "licenciaNumero", "LE" + sufijo(), "licenciaTipo", "C",
                "licenciaVigencia", hoy().plusYears(1).toString()));
        return new Escenario(despachador, clienteId, destino, unidadId, operadorId);
    }

    /** Servicio CONFIRMADO con carga dentro de {@code dias} días a las 08:00; devuelve su id. */
    protected long servicioConfirmado(Escenario e, int dias) throws Exception {
        long cotizacion = crear("/api/v1/cotizaciones", e.despachador(), Map.of("clienteId", e.clienteId(),
                "origen", "Ciudad Guzmán, Jal.", "destino", e.destino(), "pesoKg", 8500, "tipoCarga", "AGRICOLA"));
        LocalDateTime carga = LocalDateTime.of(hoy().plusDays(dias), LocalTime.of(8, 0));
        String respuesta = postJson("/api/v1/cotizaciones/" + cotizacion + "/confirmar", e.despachador(),
                        Map.of("fechaCarga", carga.toString()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    protected void asignarYSalir(Escenario e, long servicio) throws Exception {
        postJson("/api/v1/servicios/" + servicio + "/asignar", e.despachador(),
                Map.of("unidadId", e.unidadId(), "operadorId", e.operadorId()))
                .andExpect(status().isOk());
        postJson("/api/v1/servicios/" + servicio + "/seguimiento", e.despachador(),
                Map.of("evento", "SALIDA", "ubicacion", "Ciudad Guzmán, Jal."))
                .andExpect(status().isCreated());
    }

    /** Servicio que recorre todo el flujo hasta ENTREGADO; devuelve su id. */
    protected long servicioEntregado(Escenario e, int dias) throws Exception {
        long servicio = servicioConfirmado(e, dias);
        asignarYSalir(e, servicio);
        postJson("/api/v1/servicios/" + servicio + "/entregar", e.despachador(), Map.of("recibidoPor", "Andrea López"))
                .andExpect(status().isOk());
        return servicio;
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    protected static String sufijo() {
        return Long.toString(ThreadLocalRandom.current().nextLong(100_000, 999_999));
    }
}
