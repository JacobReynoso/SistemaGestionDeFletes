package mx.edu.tecnm.fletes.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;
import mx.edu.tecnm.fletes.usuario.Usuario;
import mx.edu.tecnm.fletes.usuario.UsuarioRepository;

class AuthIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void loginConCredencialesCorrectasDevuelveToken() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", ADMIN_EMAIL, "password", ADMIN_PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void loginConPasswordIncorrectoDevuelve401ConErrorUniforme() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", ADMIN_EMAIL, "password", "incorrecta"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Credenciales inválidas"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/login"));
    }

    @Test
    void registroSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                Map.of("email", "nuevo@ufletsa.com.mx", "password", "Prueba123!", "rol", "CLIENTE"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void registroConRolNoAdminDevuelve403() throws Exception {
        String tokenDespachador = tokenConRol("DISPATCHER");
        mvc.perform(post("/api/v1/auth/registro")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenDespachador))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                Map.of("email", "otro" + sufijo() + "@ufletsa.com.mx", "password", "Prueba123!",
                                        "rol", "CLIENTE"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void registroConEmailDuplicadoDevuelve409() throws Exception {
        mvc.perform(post("/api/v1/auth/registro")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(
                                Map.of("email", ADMIN_EMAIL, "password", "Prueba123!", "rol", "CONTADOR"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void passwordSeAlmacenaConBCrypt() throws Exception {
        String email = "bcrypt." + sufijo() + "@ufletsa.com.mx";
        mvc.perform(post("/api/v1/auth/registro")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenAdmin()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", "Secreta123!", "rol", "CONTADOR"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Usuario guardado = usuarioRepository.findByEmail(email).orElseThrow();
        assertThat(guardado.getPasswordHash()).startsWith("$2").isNotEqualTo("Secreta123!");
    }

    @Test
    void tokenManipuladoDevuelve401() throws Exception {
        String token = tokenAdmin();
        String manipulado = token.substring(0, token.length() - 2) + "xx";
        mvc.perform(get("/api/v1/usuarios")
                        .header(HttpHeaders.AUTHORIZATION, bearer(manipulado)))
                .andExpect(status().isUnauthorized());
    }
}
