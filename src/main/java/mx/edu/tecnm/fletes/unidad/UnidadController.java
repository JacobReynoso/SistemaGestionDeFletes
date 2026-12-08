package mx.edu.tecnm.fletes.unidad;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

@RestController
@RequestMapping("/api/v1/unidades")
@PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
@Tag(name = "Unidades", description = "Flota de unidades motrices (RF-15)")
public class UnidadController {

    private final UnidadService service;

    public UnidadController(UnidadService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar unidades (paginado), con filtros opcionales por tipo y estatus")
    public Page<UnidadResponse> listar(@RequestParam(required = false) TipoUnidad tipo,
            @RequestParam(required = false) EstatusUnidad estatus,
            @PageableDefault(size = 20, sort = "numEconomico") Pageable pageable) {
        return service.listar(tipo, estatus, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una unidad")
    public UnidadResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar una unidad")
    public ResponseEntity<UnidadResponse> crear(@Valid @RequestBody UnidadRequest req) {
        UnidadResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/v1/unidades/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una unidad")
    public UnidadResponse actualizar(@PathVariable Long id, @Valid @RequestBody UnidadRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja una unidad (baja lógica)")
    public ResponseEntity<Void> darDeBaja(@PathVariable Long id) {
        service.darDeBaja(id);
        return ResponseEntity.noContent().build();
    }
}
