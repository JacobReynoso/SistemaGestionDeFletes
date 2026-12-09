package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.security.UsuarioActual;
import mx.edu.tecnm.fletes.security.UsuarioActualService;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoRepository;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoResponse;
import mx.edu.tecnm.fletes.usuario.Rol;

@Service
@Transactional(readOnly = true)
public class ServicioService {

    private final ServicioRepository repository;
    private final SeguimientoRepository seguimientoRepository;
    private final UsuarioActualService usuarioActualService;
    private final Clock clock;

    public ServicioService(ServicioRepository repository, SeguimientoRepository seguimientoRepository,
            UsuarioActualService usuarioActualService, Clock clock) {
        this.repository = repository;
        this.seguimientoRepository = seguimientoRepository;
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

    /** El despachador ve todos; un CLIENTE solo los suyos y un OPERADOR solo los que tiene asignados. */
    public Page<ServicioResponse> listar(Long clienteId, EstadoServicio estado, Pageable pageable) {
        UsuarioActual actual = usuarioActualService.obtener();
        Long filtroCliente = actual.es(Rol.CLIENTE) ? actual.clienteId() : clienteId;
        Long filtroOperador = actual.es(Rol.OPERADOR) ? actual.operadorId() : null;
        return repository.buscar(filtroCliente, filtroOperador, estado, pageable).map(ServicioResponse::de);
    }

    /** Estado del servicio con su historial de seguimiento. */
    public ServicioDetalleResponse obtener(Long id) {
        ServicioFlete servicio = buscarAccesible(id);
        return new ServicioDetalleResponse(ServicioResponse.de(servicio),
                seguimientoRepository.findByServicioIdOrderByFechaHoraAscIdAsc(id).stream()
                        .map(SeguimientoResponse::de)
                        .toList());
    }

    /** RF-12: estado del flete por su folio, sin iniciar sesión. */
    public ConsultaPublicaResponse consultaPublica(String folio) {
        ServicioFlete s = repository.findByFolio(folio.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un servicio con el folio " + folio));
        List<ConsultaPublicaResponse.Evento> historial = seguimientoRepository
                .findByServicioIdOrderByFechaHoraAscIdAsc(s.getId()).stream()
                .map(e -> new ConsultaPublicaResponse.Evento(e.getEvento(), e.getFechaHora(), e.getUbicacion()))
                .toList();
        return new ConsultaPublicaResponse(s.getFolio(), s.getEstado(), s.getCotizacion().getRuta().getOrigen(),
                s.getCotizacion().getRuta().getDestino(), s.getFechaCarga(), s.getFechaEntregaEstimada(),
                s.getFechaEntregaReal(), historial);
    }

    public ServicioResponse respuesta(ServicioFlete servicio) {
        return ServicioResponse.de(servicio);
    }

    /**
     * Busca el servicio y verifica que el usuario pueda verlo u operarlo: un CLIENTE
     * solo los suyos y un OPERADOR solo los que conduce.
     */
    public ServicioFlete buscarAccesible(Long id) {
        ServicioFlete servicio = repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio", id));
        UsuarioActual actual = usuarioActualService.obtener();
        if (actual.es(Rol.CLIENTE) && !servicio.getCliente().getId().equals(actual.clienteId())) {
            throw new AccessDeniedException("El servicio no pertenece al cliente");
        }
        if (actual.es(Rol.OPERADOR)
                && (servicio.getOperador() == null || !servicio.getOperador().getId().equals(actual.operadorId()))) {
            throw new AccessDeniedException("El servicio no está asignado al operador");
        }
        return servicio;
    }
}
