package mx.edu.tecnm.fletes.tarifa;

import java.net.URI;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

@RestController
@RequestMapping("/api/v1/tarifas")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Tarifas", description = "Tarifas por ruta y tipo de unidad con vigencia (RF-21)")
public class TarifaController {

    private final TarifaService service;

    public TarifaController(TarifaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar tarifas (paginado), con filtros opcionales por ruta y tipo de unidad")
    public Page<TarifaResponse> listar(@RequestParam(required = false) Long rutaId,
            @RequestParam(required = false) TipoUnidad tipoUnidad,
            @PageableDefault(size = 20, sort = "vigenteDesde") Pageable pageable) {
        return service.listar(rutaId, tipoUnidad, pageable);
    }

    @GetMapping("/vigente")
    @Operation(summary = "Tarifa vigente de una ruta y tipo de unidad en una fecha (por defecto, hoy)")
    public TarifaResponse vigente(@RequestParam Long rutaId, @RequestParam TipoUnidad tipoUnidad,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return service.vigente(rutaId, tipoUnidad, fecha);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una tarifa")
    public TarifaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar una tarifa")
    public ResponseEntity<TarifaResponse> crear(@Valid @RequestBody TarifaRequest req) {
        TarifaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/v1/tarifas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una tarifa")
    public TarifaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TarifaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una tarifa")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
