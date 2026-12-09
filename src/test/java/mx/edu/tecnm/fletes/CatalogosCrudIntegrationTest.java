package mx.edu.tecnm.fletes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Operaciones de consulta, edición y baja de los catálogos que no cubren las
 * pruebas de reglas de negocio de cada módulo.
 */
class CatalogosCrudIntegrationTest extends AbstractIntegrationTest {

    private String admin;

    @BeforeEach
    void setUp() throws Exception {
        admin = tokenAdmin();
    }

    @Test
    void usuariosSeListanConsultanYCambianDeRol() throws Exception {
        String email = "cambio." + sufijo() + "@ufletsa.com.mx";
        long id = crear("/api/v1/auth/registro", admin, Map.of("email", email, "password", "Prueba123!",
                "rol", "DISPATCHER"));
        consultar("/api/v1/usuarios?size=5").andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray());
        consultar("/api/v1/usuarios/" + id).andExpect(jsonPath("$.email").value(email));
        editar("/api/v1/usuarios/" + id, Map.of("rol", "CONTADOR", "activo", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("CONTADOR"))
                .andExpect(jsonPath("$.activo").value(false));
        // Un usuario desactivado ya no inicia sesión
        postJson("/api/v1/auth/login", admin, Map.of("email", email, "password", "Prueba123!"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void operadoresSeEditanYDesactivan() throws Exception {
        Map<String, Object> datos = new HashMap<>(Map.of("nombre", "Luis Pérez", "licenciaNumero", "LC" + sufijo(),
                "licenciaTipo", "b", "licenciaVigencia", hoy().plusDays(10).toString()));
        long id = crear("/api/v1/operadores", admin, datos);
        datos.put("licenciaVigencia", hoy().plusYears(2).toString());
        editar("/api/v1/operadores/" + id, datos)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.licenciaTipo").value("B"));
        mvc.perform(delete("/api/v1/operadores/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        consultar("/api/v1/operadores/" + id).andExpect(jsonPath("$.activo").value(false));
        consultar("/api/v1/operadores?activo=false").andExpect(status().isOk());
    }

    @Test
    void rutasYTarifasSeEditanConsultanYEliminan() throws Exception {
        Map<String, Object> ruta = new HashMap<>(Map.of("origen", "Zapotlán", "destino", "Tecomán " + sufijo(),
                "distanciaKm", 120, "tiempoEstimadoHoras", 2));
        long rutaId = crear("/api/v1/rutas", admin, ruta);
        ruta.put("distanciaKm", 125);
        editar("/api/v1/rutas/" + rutaId, ruta).andExpect(jsonPath("$.distanciaKm").value(125));
        consultar("/api/v1/rutas/" + rutaId).andExpect(status().isOk());

        Map<String, Object> tarifa = new HashMap<>(Map.of("rutaId", rutaId, "tipoUnidad", "RABON",
                "precioPorKm", "18.00", "precioBase", "900.00", "vigenteDesde", hoy().toString()));
        long tarifaId = crear("/api/v1/tarifas", admin, tarifa);
        tarifa.put("precioPorKm", "19.50");
        editar("/api/v1/tarifas/" + tarifaId, tarifa).andExpect(jsonPath("$.precioPorKm").value(19.5));
        consultar("/api/v1/tarifas/" + tarifaId).andExpect(status().isOk());
        consultar("/api/v1/tarifas?rutaId=" + rutaId + "&tipoUnidad=RABON")
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mvc.perform(delete("/api/v1/tarifas/" + tarifaId).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        consultar("/api/v1/tarifas/" + tarifaId).andExpect(status().isNotFound());
    }

    @Test
    void remolquesYUnidadesSeEditanYConsultan() throws Exception {
        Map<String, Object> unidad = new HashMap<>(Map.of("numEconomico", "K-" + sufijo(), "placas", "KEN" + sufijo(),
                "marca", "Kenworth", "modelo", "T880", "anio", 2023, "tipo", "TRACTOCAMION", "capacidadKg", 30000));
        long unidadId = crear("/api/v1/unidades", admin, unidad);
        unidad.put("modelo", "T880S");
        editar("/api/v1/unidades/" + unidadId, unidad).andExpect(jsonPath("$.modelo").value("T880S"));

        Map<String, Object> remolque = new HashMap<>(Map.of("numEconomico", "RC-" + sufijo(), "placas", "RCJ" + sufijo(),
                "tipo", "CAJA_SECA", "capacidadKg", 25000));
        long remolqueId = crear("/api/v1/remolques", admin, remolque);
        remolque.put("unidadId", unidadId);
        editar("/api/v1/remolques/" + remolqueId, remolque).andExpect(jsonPath("$.unidadId").value(unidadId));
        consultar("/api/v1/remolques?size=5").andExpect(status().isOk());
        mvc.perform(delete("/api/v1/remolques/" + remolqueId).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        consultar("/api/v1/remolques/" + remolqueId).andExpect(jsonPath("$.estatus").value("BAJA"));
    }

    @Test
    void mantenimientosSeReprogramanCancelanYListan() throws Exception {
        long unidadId = crear("/api/v1/unidades", admin, Map.of("numEconomico", "MR-" + sufijo(),
                "placas", "MRP" + sufijo(), "marca", "Isuzu", "modelo", "ELF", "anio", 2020, "tipo", "PICKUP",
                "capacidadKg", 3000));
        Map<String, Object> datos = new HashMap<>(Map.of("unidadId", unidadId, "tipo", "CORRECTIVO",
                "descripcion", "Cambio de balatas", "fechaProgramada", hoy().plusDays(5).toString()));
        long id = crear("/api/v1/mantenimientos", admin, datos);
        datos.put("fechaProgramada", hoy().plusDays(6).toString());
        editar("/api/v1/mantenimientos/" + id, datos)
                .andExpect(jsonPath("$.fechaProgramada").value(hoy().plusDays(6).toString()));
        mvc.perform(post("/api/v1/mantenimientos/" + id + "/cancelar").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(jsonPath("$.estado").value("CANCELADO"));
        consultar("/api/v1/mantenimientos?unidadId=" + unidadId).andExpect(jsonPath("$.page.totalElements").value(1));
        consultar("/api/v1/mantenimientos/" + id).andExpect(status().isOk());
    }

    @Test
    void cotizacionesYServiciosSeListan() throws Exception {
        Escenario e = escenario();
        servicioConfirmado(e, 40);
        mvc.perform(get("/api/v1/cotizaciones").param("estado", "CONFIRMADA")
                        .header(HttpHeaders.AUTHORIZATION, bearer(e.despachador())))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/servicios").param("clienteId", String.valueOf(e.clienteId()))
                        .header(HttpHeaders.AUTHORIZATION, bearer(e.despachador())))
                .andExpect(jsonPath("$.page.totalElements").value(1));
        mvc.perform(get("/api/v1/facturas").header(HttpHeaders.AUTHORIZATION, bearer(tokenConRol("CONTADOR"))))
                .andExpect(status().isOk());
    }

    private ResultActions consultar(String url) throws Exception {
        return mvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, bearer(admin)));
    }

    private ResultActions editar(String url, Object cuerpo) throws Exception {
        return mvc.perform(put(url).header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(cuerpo)));
    }
}
