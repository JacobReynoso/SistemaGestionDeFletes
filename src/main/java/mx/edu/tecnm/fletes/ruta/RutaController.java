package mx.edu.tecnm.fletes.ruta;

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
@RequestMapping("/api/v1/rutas")
@PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
@Tag(name = "Rutas", description = "Rutas troncales con distancia y tiempo estimado (RF-20)")
public class RutaController {

    private final RutaService service;

    public RutaController(RutaService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar rutas (paginado); por defecto solo las activas")
    public Page<RutaResponse> listar(@RequestParam(defaultValue = "true") boolean activo,
            @PageableDefault(size = 20, sort = "origen") Pageable pageable) {
        return service.listar(activo, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una ruta")
    public RutaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar una ruta")
    public ResponseEntity<RutaResponse> crear(@Valid @RequestBody RutaRequest req) {
        RutaResponse creada = service.crear(req);
        return ResponseEntity.created(URI.create("/api/v1/rutas/" + creada.id())).body(creada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar una ruta")
    public RutaResponse actualizar(@PathVariable Long id, @Valid @RequestBody RutaRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar una ruta (baja lógica)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        service.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
