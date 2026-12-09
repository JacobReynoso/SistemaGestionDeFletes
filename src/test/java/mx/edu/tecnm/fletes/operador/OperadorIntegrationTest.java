package mx.edu.tecnm.fletes.operador;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class OperadorIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/operadores";

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = tokenConRol("DISPATCHER");
    }

    @Test
    void registrarOperadorCalculaVigenciaDeLicencia() throws Exception {
        postJson(URL, token, operador("LF" + sufijo(), hoy().plusDays(90)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.licenciaVigente").value(true))
                .andExpect(jsonPath("$.diasParaVencer").value(90));
    }

    @Test
    void licenciaDuplicadaDevuelve409() throws Exception {
        String licencia = "LF" + sufijo();
        crear(URL, token, operador(licencia, hoy().plusYears(1)));
        postJson(URL, token, operador(licencia, hoy().plusYears(2)))
                .andExpect(status().isConflict());
    }

    @Test
    void tipoDeLicenciaInvalidoDevuelve400() throws Exception {
        Map<String, Object> datos = operador("LF" + sufijo(), hoy().plusYears(1));
        datos.put("licenciaTipo", "Z");
        postJson(URL, token, datos)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("licenciaTipo")));
    }

    @Test
    void licenciasPorVencerIncluyeProximasYVencidas() throws Exception {
        String porVencer = "LV" + sufijo();
        String vencida = "LX" + sufijo();
        String lejana = "LL" + sufijo();
        crear(URL, token, operador(porVencer, hoy().plusDays(10)));
        crear(URL, token, operador(vencida, hoy().minusDays(5)));
        crear(URL, token, operador(lejana, hoy().plusDays(200)));

        mvc.perform(get(URL + "/licencias-por-vencer").param("dias", "30")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].licenciaNumero", hasItem(porVencer)))
                .andExpect(jsonPath("$[*].licenciaNumero", hasItem(vencida)))
                .andExpect(jsonPath("$[*].licenciaNumero", not(hasItem(lejana))));
    }

    private static Map<String, Object> operador(String licencia, LocalDate vigencia) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", "José Luis Gómez");
        datos.put("licenciaNumero", licencia);
        datos.put("licenciaTipo", "E");
        datos.put("licenciaVigencia", vigencia.toString());
        datos.put("telefono", "3411122334");
        return datos;
    }
}
