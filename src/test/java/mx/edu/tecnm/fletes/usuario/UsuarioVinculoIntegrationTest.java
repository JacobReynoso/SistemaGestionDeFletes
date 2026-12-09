package mx.edu.tecnm.fletes.usuario;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class UsuarioVinculoIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/auth/registro";

    private String admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
    }

    @Test
    void clienteSinClienteIdDevuelve400() throws Exception {
        postJson(URL, admin, Map.of("email", "c" + sufijo() + "@correo.mx", "password", "Prueba123!", "rol", "CLIENTE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El rol CLIENTE requiere clienteId y no admite operadorId"));
    }

    @Test
    void despachadorNoSeVinculaConCliente() throws Exception {
        long clienteId = crearCliente(admin);
        postJson(URL, admin, Map.of("email", "d" + sufijo() + "@ufletsa.com.mx", "password", "Prueba123!",
                        "rol", "DISPATCHER", "clienteId", clienteId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void operadorSeVinculaUnaSolaVez() throws Exception {
        long operadorId = crear("/api/v1/operadores", admin, Map.of("nombre", "Ramón Ortiz", "licenciaNumero",
                "LO" + sufijo(), "licenciaTipo", "E", "licenciaVigencia", hoy().plusYears(1).toString()));

        postJson(URL, admin, Map.of("email", "op" + sufijo() + "@ufletsa.com.mx", "password", "Prueba123!",
                        "rol", "OPERADOR", "operadorId", operadorId))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.operadorId").value(operadorId));

        postJson(URL, admin, Map.of("email", "op" + sufijo() + "@ufletsa.com.mx", "password", "Prueba123!",
                        "rol", "OPERADOR", "operadorId", operadorId))
                .andExpect(status().isConflict());
    }
}
