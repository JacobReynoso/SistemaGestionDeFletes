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
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/remolques")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Remolques", description = "Remolques y su asignación a tractocamiones (RF-16)")
public class RemolqueController {

    private final RemolqueService service;

    public RemolqueController(RemolqueService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar remolques (paginado)")
    public Page<RemolqueResponse> listar(@PageableDefault(size = 20, sort = "numEconomico") Pageable pageable) {
        return service.listar(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un remolque")
    public RemolqueResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @Operation(summary = "Registrar un remolque (opcionalmente asignado a un tractocamión)")
    public ResponseEntity<RemolqueResponse> crear(@Valid @RequestBody RemolqueRequest req) {
        RemolqueResponse creado = service.crear(req);
        return ResponseEntity.created(URI.create("/api/v1/remolques/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar un remolque o cambiar su asignación (unidadId nulo lo deja libre)")
    public RemolqueResponse actualizar(@PathVariable Long id, @Valid @RequestBody RemolqueRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja un remolque (baja lógica)")
    public ResponseEntity<Void> darDeBaja(@PathVariable Long id) {
        service.darDeBaja(id);
        return ResponseEntity.noContent().build();
    }
}
