package mx.edu.tecnm.fletes.cotizacion;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import mx.edu.tecnm.fletes.servicio.ServicioResponse;

@RestController
@RequestMapping("/api/v1/cotizaciones")
@PreAuthorize("hasAnyRole('CLIENTE', 'DISPATCHER')")
@Tag(name = "Cotizaciones", description = "Solicitud, cálculo, historial y confirmación de cotizaciones (RF-05 a RF-08)")
public class CotizacionController {

    private final CotizacionService service;

    public CotizacionController(CotizacionService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Solicitar una cotización; el monto se calcula con la tarifa vigente")
    public ResponseEntity<CotizacionResponse> cotizar(@Valid @RequestBody CotizacionRequest req) {
        CotizacionResponse creada = service.cotizar(req);
        return ResponseEntity.created(URI.create("/api/v1/cotizaciones/" + creada.id())).body(creada);
    }

    @GetMapping
    @Operation(summary = "Historial de cotizaciones (paginado); el cliente solo ve las suyas")
    public Page<CotizacionResponse> listar(@RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) EstadoCotizacion estado,
            @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return service.listar(clienteId, estado, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una cotización")
    public CotizacionResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/{id}/confirmar")
    @PreAuthorize("hasRole('DISPATCHER')")
    @Operation(summary = "Confirmar la cotización y crear el servicio de flete (solo despachador)")
    public ResponseEntity<ServicioResponse> confirmar(@PathVariable Long id,
            @Valid @RequestBody ConfirmarCotizacionRequest req) {
        ServicioResponse servicio = service.confirmar(id, req);
        return ResponseEntity.created(URI.create("/api/v1/servicios/" + servicio.id())).body(servicio);
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar una cotización pendiente")
    public CotizacionResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }
}
