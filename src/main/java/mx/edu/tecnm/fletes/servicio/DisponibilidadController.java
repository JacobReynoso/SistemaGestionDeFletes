package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.UnidadResponse;

/**
 * Disponibilidad de unidades por fechas (RF-19). Vive en el módulo de servicios
 * porque depende de las asignaciones y los mantenimientos.
 */
@RestController
@RequestMapping("/api/v1/unidades/disponibles")
@PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
@Tag(name = "Unidades")
public class DisponibilidadController {

    private final OperacionServicioService operacion;

    public DisponibilidadController(OperacionServicioService operacion) {
        this.operacion = operacion;
    }

    @GetMapping
    @Operation(summary = "Unidades libres entre dos fechas, con filtros opcionales por tipo y peso a transportar")
    public List<UnidadResponse> disponibles(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) TipoUnidad tipo,
            @RequestParam(required = false) BigDecimal pesoKg) {
        return operacion.unidadesDisponibles(desde, hasta, tipo, pesoKg);
    }
}
