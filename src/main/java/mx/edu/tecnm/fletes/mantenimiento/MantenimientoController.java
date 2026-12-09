package mx.edu.tecnm.fletes.mantenimiento;

import java.net.URI;
import java.util.List;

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
@RequestMapping("/api/v1/mantenimientos")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Mantenimientos", description = "Mantenimientos preventivos y correctivos (RF-18)")
public class MantenimientoController {

    private final MantenimientoService service;

    public MantenimientoController(MantenimientoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar mantenimientos (paginado), opcionalmente de una unidad")
    public Page<MantenimientoResponse> listar(@RequestParam(required = false) Long unidadId,
            @PageableDefault(size = 20, sort = "fechaProgramada") Pageable pageable) {
        return service.listar(unidadId, pageable);
    }

    @GetMapping("/proximos")
    @Operation(summary = "Mantenimientos programados para los próximos días (por defecto 15), incluidos los atrasados")
    public List<MantenimientoResponse> proximos(@RequestParam(defaultValue = "15") int dias) {
        return service.proximos(dias);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un mantenimiento")
    public MantenimientoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Programar un mantenimiento")
    public ResponseEntity<MantenimientoResponse> programar(@Valid @RequestBody MantenimientoRequest req) {
        MantenimientoResponse creado = service.programar(req);
        return ResponseEntity.created(URI.create("/api/v1/mantenimientos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reprogramar un mantenimiento (solo en estado PROGRAMADO)")
    public MantenimientoResponse actualizar(@PathVariable Long id, @Valid @RequestBody MantenimientoRequest req) {
        return service.actualizar(id, req);
    }

    @PostMapping("/{id}/iniciar")
    @Operation(summary = "Iniciar el mantenimiento: la unidad pasa a EN_MANTENIMIENTO")
    public MantenimientoResponse iniciar(@PathVariable Long id) {
        return service.iniciar(id);
    }

    @PostMapping("/{id}/completar")
    @Operation(summary = "Registrar el mantenimiento realizado: la unidad vuelve a DISPONIBLE")
    public MantenimientoResponse completar(@PathVariable Long id,
            @Valid @RequestBody CompletarMantenimientoRequest req) {
        return service.completar(id, req);
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar el mantenimiento")
    public MantenimientoResponse cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un mantenimiento PROGRAMADO")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
