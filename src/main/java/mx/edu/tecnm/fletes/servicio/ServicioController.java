package mx.edu.tecnm.fletes.servicio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/servicios")
@PreAuthorize("hasRole('DISPATCHER')")
@Tag(name = "Servicios", description = "Servicios de flete (RF-08 a RF-14)")
public class ServicioController {

    private final ServicioService service;

    public ServicioController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar servicios (paginado), con filtros opcionales por cliente y estado")
    public Page<ServicioResponse> listar(@RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) EstadoServicio estado,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return service.listar(clienteId, estado, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('DISPATCHER', 'CLIENTE')")
    @Operation(summary = "Consultar un servicio (el cliente solo los suyos)")
    public ServicioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }
}
