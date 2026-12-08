package mx.edu.tecnm.fletes.cliente;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import mx.edu.tecnm.fletes.AbstractIntegrationTest;

class ClienteIntegrationTest extends AbstractIntegrationTest {

    private static final String URL = "/api/v1/clientes";

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = tokenAdmin();
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void rolContadorNoPuedeGestionarClientes() throws Exception {
        mvc.perform(get(URL).header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("CONTADOR"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void despachadorRegistraClienteYDevuelve201() throws Exception {
        String rfc = rfcEmpresa();
        mvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("DISPATCHER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(cliente(rfc.toLowerCase()))))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, containsString(URL + "/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.rfc").value(rfc))
                .andExpect(jsonPath("$.activo").value(true));
    }

    @Test
    void rfcDuplicadoDevuelve409() throws Exception {
        String rfc = rfcEmpresa();
        crear(rfc);
        mvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(cliente(rfc))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe un cliente con el RFC " + rfc));
    }

    @Test
    void datosInvalidosDevuelven400ConDetalle() throws Exception {
        Map<String, Object> invalido = cliente("RFC-MAL");
        invalido.put("razonSocial", "");
        mvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("rfc")))
                .andExpect(jsonPath("$.message", containsString("razonSocial")))
                .andExpect(jsonPath("$.path").value(URL));
    }

    @Test
    void clienteInexistenteDevuelve404() throws Exception {
        mvc.perform(get(URL + "/999999").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente con id 999999 no encontrado"));
    }

    @Test
    void editarCliente() throws Exception {
        long id = crear(rfcEmpresa());
        Map<String, Object> cambios = cliente(rfcEmpresa());
        cambios.put("razonSocial", "Empacadora Sur de Jalisco");
        mvc.perform(put(URL + "/" + id)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(cambios)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razonSocial").value("Empacadora Sur de Jalisco"));
    }

    @Test
    void desactivarClienteEsBajaLogica() throws Exception {
        long id = crear(rfcEmpresa());
        mvc.perform(delete(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent());
        mvc.perform(get(URL + "/" + id).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));
    }

    @Test
    void listadoEsPaginado() throws Exception {
        crear(rfcEmpresa());
        mvc.perform(get(URL).param("size", "5").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.size").value(5))
                .andExpect(jsonPath("$.page.totalElements").isNumber());
    }

    private long crear(String rfc) throws Exception {
        String respuesta = mvc.perform(post(URL)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(cliente(rfc))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("id").asLong();
    }

    private static Map<String, Object> cliente(String rfc) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("razonSocial", "Agrícola Zapotlán S.A. de C.V.");
        datos.put("rfc", rfc);
        datos.put("contacto", "Laura Méndez");
        datos.put("telefono", "3414123456");
        datos.put("email", "compras@agricolazapotlan.mx");
        datos.put("tipo", "EMPRESA");
        return datos;
    }

    /** RFC de persona moral con formato válido y único por prueba. */
    private static String rfcEmpresa() {
        return "AZA" + sufijo() + "AB1";
    }
}
