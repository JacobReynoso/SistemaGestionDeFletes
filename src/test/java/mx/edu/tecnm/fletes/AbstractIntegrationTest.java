package mx.edu.tecnm.fletes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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

    protected static String bearer(String token) {
        return "Bearer " + token;
    }

    protected static String sufijo() {
        return Long.toString(ThreadLocalRandom.current().nextLong(100_000, 999_999));
    }
}
