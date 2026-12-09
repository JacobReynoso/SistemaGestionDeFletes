package mx.edu.tecnm.fletes.factura;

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

@RestController
@RequestMapping("/api/v1/facturas")
@PreAuthorize("hasRole('CONTADOR')")
@Tag(name = "Facturas", description = "Facturación de servicios entregados y registro de pagos (RF-22, RF-23)")
public class FacturaController {

    private final FacturaService service;

    public FacturaController(FacturaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Facturar un servicio entregado (subtotal, IVA 16 %, total)")
    public ResponseEntity<FacturaResponse> facturar(@Valid @RequestBody FacturaRequest req) {
        FacturaResponse creada = service.facturar(req);
        return ResponseEntity.created(URI.create("/api/v1/facturas/" + creada.id())).body(creada);
    }

    @GetMapping
    @Operation(summary = "Listar facturas (paginado), con filtros opcionales por estado y cliente")
    public Page<FacturaResponse> listar(@RequestParam(required = false) EstadoFactura estado,
            @RequestParam(required = false) Long clienteId,
            @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listar(estado, clienteId, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una factura")
    public FacturaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/{id}/pago")
    @Operation(summary = "Registrar el pago de la factura (transferencia o efectivo)")
    public FacturaResponse registrarPago(@PathVariable Long id, @Valid @RequestBody PagoRequest req) {
        return service.registrarPago(id, req);
    }
}
