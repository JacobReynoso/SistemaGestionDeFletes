package mx.edu.tecnm.fletes.servicio;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Seguimiento público (RF-12). La ruta /api/v1/publico/** no requiere token
 * (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/publico/servicios")
@Tag(name = "Seguimiento público", description = "Consulta del estado de un flete por su folio, sin sesión (RF-12)")
public class ConsultaPublicaController {

    private final ServicioService service;

    public ConsultaPublicaController(ServicioService service) {
        this.service = service;
    }

    @GetMapping("/{folio}")
    @SecurityRequirements
    @Operation(summary = "Estado e historial de un flete por su folio (público)")
    public ConsultaPublicaResponse consultar(@PathVariable String folio) {
        return service.consultaPublica(folio);
    }
}
