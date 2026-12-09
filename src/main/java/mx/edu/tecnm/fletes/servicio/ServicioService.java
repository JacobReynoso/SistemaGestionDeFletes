package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.security.UsuarioActual;
import mx.edu.tecnm.fletes.security.UsuarioActualService;
import mx.edu.tecnm.fletes.usuario.Rol;

@Service
@Transactional(readOnly = true)
public class ServicioService {

    private final ServicioRepository repository;
    private final UsuarioActualService usuarioActualService;
    private final Clock clock;

    public ServicioService(ServicioRepository repository, UsuarioActualService usuarioActualService, Clock clock) {
        this.repository = repository;
        this.usuarioActualService = usuarioActualService;
        this.clock = clock;
    }

    /**
     * Crea el servicio a partir de una cotización confirmada (RF-08). La entrega
     * estimada es la fecha de carga más el tiempo estimado de la ruta.
     */
    @Transactional
    public ServicioFlete crearDesdeCotizacion(Cotizacion cotizacion, LocalDateTime fechaCarga) {
        BigDecimal minutos = cotizacion.getRuta().getTiempoEstimadoHoras().multiply(BigDecimal.valueOf(60));
        LocalDateTime entregaEstimada = fechaCarga.plusMinutes(minutos.longValue());
        String folio = String.format("FL-%d-%03d", LocalDate.now(clock).getYear(), repository.siguienteFolio());
        return repository.save(new ServicioFlete(folio, cotizacion, fechaCarga, entregaEstimada));
    }

    public Page<ServicioResponse> listar(Long clienteId, EstadoServicio estado, Pageable pageable) {
        return repository.buscar(clienteId, estado, pageable).map(ServicioResponse::de);
    }

    /** Un CLIENTE solo puede consultar sus propios servicios. */
    public ServicioResponse obtener(Long id) {
        ServicioFlete servicio = buscar(id);
        UsuarioActual actual = usuarioActualService.obtener();
        if (actual.es(Rol.CLIENTE) && !servicio.getCliente().getId().equals(actual.clienteId())) {
            throw new AccessDeniedException("El servicio no pertenece al cliente");
        }
        return ServicioResponse.de(servicio);
    }

    public ServicioResponse respuesta(ServicioFlete servicio) {
        return ServicioResponse.de(servicio);
    }

    private ServicioFlete buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Servicio", id));
    }
}
