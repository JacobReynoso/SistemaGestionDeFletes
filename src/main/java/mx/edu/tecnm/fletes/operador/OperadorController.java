package mx.edu.tecnm.fletes.operador;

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
@RequestMapping("/api/v1/operadores")
@PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
@Tag(name = "Operadores", description = "Operadores y vigencia de licencias (RF-17)")
public class OperadorController {

    private final OperadorService service;

    public OperadorController(OperadorService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar operadores (paginado); por defecto solo los activos")
    public Page<OperadorResponse> listar(@RequestParam(defaultValue = "true") boolean activo,
            @PageableDefault(size = 20, sort = "nombre") Pageable pageable) {
        return service.listar(activo, pageable);
    }

    @GetMapping("/licencias-por-vencer")
    @Operation(summary = "Operadores con licencia vencida o que vence en los próximos días (por defecto 30)")
    public List<OperadorResponse> licenciasPorVencer(@RequestParam(defaultValue = "30") int dias) {
        return service.licenciasPorVencer(dias);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un operador")
    public OperadorResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un operador")
    public ResponseEntity<OperadorResponse> crear(@Valid @RequestBody OperadorRequest req) {
        OperadorResponse creado = service.crear(req);
        return ResponseEntity.created(URI.create("/api/v1/operadores/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un operador (incluye renovación de licencia)")
    public OperadorResponse actualizar(@PathVariable Long id, @Valid @RequestBody OperadorRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar un operador (baja lógica)")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        service.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
