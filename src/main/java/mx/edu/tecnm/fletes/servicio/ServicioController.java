package mx.edu.tecnm.fletes.servicio;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.edu.tecnm.fletes.cotizacion.ConfirmarCotizacionRequest;
import mx.edu.tecnm.fletes.cotizacion.CotizacionService;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoRequest;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoResponse;

/**
 * Servicios de flete. El despachador opera todos; el OPERADOR solo los que
 * tiene asignados y el CLIENTE solo consulta los suyos.
 */
@RestController
@RequestMapping("/api/v1/servicios")
@PreAuthorize("hasRole('DISPATCHER')")
@Tag(name = "Servicios", description = "Operación de los servicios de flete (RF-08 a RF-11, RF-13, RF-14)")
public class ServicioController {

    private final ServicioService service;
    private final OperacionServicioService operacion;
    private final CotizacionService cotizacionService;

    public ServicioController(ServicioService service, OperacionServicioService operacion,
            CotizacionService cotizacionService) {
        this.service = service;
        this.operacion = operacion;
        this.cotizacionService = cotizacionService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DISPATCHER', 'CLIENTE', 'OPERADOR', 'CONTADOR')")
    @Operation(summary = "Listar servicios (paginado); el cliente ve los suyos, el operador los asignados y el contador consulta los entregados para facturar")
    public Page<ServicioResponse> listar(@RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) EstadoServicio estado,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.listar(clienteId, estado, pageable);
    }

    @PostMapping
    @Operation(summary = "Crear el servicio a partir de una cotización (equivale a confirmarla)")
    public ResponseEntity<ServicioResponse> crear(@Valid @RequestBody CrearServicioRequest req) {
        ServicioResponse creado = cotizacionService.confirmar(req.cotizacionId(),
                new ConfirmarCotizacionRequest(req.fechaCarga()));
        return ResponseEntity.created(URI.create("/api/v1/servicios/" + creado.id())).body(creado);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DISPATCHER', 'CLIENTE', 'OPERADOR', 'CONTADOR')")
    @Operation(summary = "Estado del servicio con su historial de seguimiento")
    public ServicioDetalleResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/{id}/asignar")
    @Operation(summary = "Asignar unidad y operador (valida solapamiento de fechas y licencia vigente)")
    public ServicioResponse asignar(@PathVariable Long id, @Valid @RequestBody AsignacionRequest req) {
        return operacion.asignar(id, req);
    }

    @PostMapping("/{id}/seguimiento")
    @PreAuthorize("hasAnyRole('DISPATCHER', 'OPERADOR')")
    @Operation(summary = "Registrar un evento: SALIDA, EN_RUTA, LLEGADA, INCIDENCIA o REANUDACION")
    public ResponseEntity<SeguimientoResponse> registrarSeguimiento(@PathVariable Long id,
            @Valid @RequestBody SeguimientoRequest req) {
        SeguimientoResponse creado = operacion.registrarSeguimiento(id, req);
        return ResponseEntity.created(URI.create("/api/v1/servicios/" + id + "/seguimiento")).body(creado);
    }

    @GetMapping("/{id}/seguimiento")
    @PreAuthorize("hasAnyRole('DISPATCHER', 'CLIENTE', 'OPERADOR')")
    @Operation(summary = "Historial de seguimiento del servicio")
    public List<SeguimientoResponse> historial(@PathVariable Long id) {
        return operacion.historial(id);
    }

    @PostMapping("/{id}/entregar")
    @PreAuthorize("hasAnyRole('DISPATCHER', 'OPERADOR')")
    @Operation(summary = "Confirmar la entrega con evidencia; la unidad vuelve a DISPONIBLE")
    public ServicioResponse entregar(@PathVariable Long id, @Valid @RequestBody EntregaRequest req) {
        return operacion.entregar(id, req);
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar el servicio antes de la salida o por una incidencia; libera unidad y operador")
    public ServicioResponse cancelar(@PathVariable Long id, @Valid @RequestBody CancelacionRequest req) {
        return operacion.cancelar(id, req);
    }
}
