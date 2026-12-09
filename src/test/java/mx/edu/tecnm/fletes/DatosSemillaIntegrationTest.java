package mx.edu.tecnm.fletes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Verifica que los datos semilla de la demo (db/seed) se cargan sobre el esquema
 * y cumplen el Apéndice A. Usa su propia base de datos para no mezclar estos
 * datos con las demás pruebas.
 */
@Testcontainers
@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/seed")
@AutoConfigureMockMvc
class DatosSemillaIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void cumpleElApendiceA() {
        assertThat(contar("select count(*) from clientes")).isEqualTo(6);
        assertThat(contar("select count(*) from clientes where tipo = 'PARTICULAR'")).isEqualTo(1);
        assertThat(contar("select count(*) from unidades")).isEqualTo(8);
        assertThat(contar("select count(*) from unidades where tipo = 'TRACTOCAMION'")).isEqualTo(3);
        assertThat(contar("select count(*) from remolques")).isEqualTo(4);
        assertThat(contar("select count(*) from operadores")).isEqualTo(6);
        assertThat(contar("select count(*) from rutas")).isEqualTo(6);
        assertThat(contar("select count(*) from tarifas")).isEqualTo(25);
        assertThat(contar("select count(*) from cotizaciones")).isEqualTo(10);
        assertThat(contar("select count(*) from cotizaciones where estado = 'PENDIENTE'")).isEqualTo(2);
        assertThat(contar("select count(*) from servicios where estado = 'CONFIRMADO'")).isEqualTo(1);
        assertThat(contar("select count(*) from servicios where estado = 'ASIGNADO'")).isEqualTo(2);
        assertThat(contar("select count(*) from servicios where estado = 'EN_TRANSITO'")).isEqualTo(2);
        assertThat(contar("select count(*) from servicios where estado = 'ENTREGADO'")).isEqualTo(2);
        assertThat(contar("select count(*) from servicios where estado = 'FACTURADO'")).isEqualTo(1);
        assertThat(contar("select count(*) from facturas")).isEqualTo(1);
    }

    @Test
    void losMontosCoincidenConLaTarifaYElIva() {
        // Torton Cd. Guzmán–Guadalajara: 1,450 + 20 × 130 = 4,050.00; IVA 648.00; total 4,698.00
        assertThat(contar("select count(*) from cotizaciones where folio like 'COT-%-004' and monto = 4050.00")).isEqualTo(1);
        assertThat(contar("select count(*) from facturas where subtotal = 4050.00 and iva = 648.00 and total = 4698.00"))
                .isEqualTo(1);
    }

    @Test
    void losUsuariosDeDemostracionInicianSesionYLosFoliosContinuan() throws Exception {
        String token = json.readTree(mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "despacho@ufletsa.com.mx",
                                "password", "Despacho123!"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString()).get("token").asText();

        mvc.perform(get("/api/v1/operadores/licencias-por-vencer").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].licenciaNumero").value("LFE0034567"));

        // La siguiente cotización recibe el folio 011 y un id nuevo, sin chocar con los semilla
        mvc.perform(post("/api/v1/cotizaciones").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("clienteId", 2, "origen", "Ciudad Guzmán, Jal.",
                                "destino", "Guadalajara, Jal.", "pesoKg", 5000, "tipoCarga", "AGRICOLA"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.folio", endsWith("-011")));

        for (String email : new String[] {"contador@ufletsa.com.mx", "compras@agricolazapotlan.mx",
                "ramon.ortiz@ufletsa.com.mx"}) {
            String password = switch (email) {
                case "contador@ufletsa.com.mx" -> "Contador123!";
                case "compras@agricolazapotlan.mx" -> "Cliente123!";
                default -> "Operador123!";
            };
            mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                    .andExpect(status().isOk());
        }
    }

    private Integer contar(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
