package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.common.SolicitudInvalidaException;
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.mantenimiento.MantenimientoService;
import mx.edu.tecnm.fletes.operador.Operador;
import mx.edu.tecnm.fletes.operador.OperadorService;
import mx.edu.tecnm.fletes.security.UsuarioActualService;
import mx.edu.tecnm.fletes.seguimiento.Seguimiento;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoRepository;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoRequest;
import mx.edu.tecnm.fletes.seguimiento.SeguimientoResponse;
import mx.edu.tecnm.fletes.seguimiento.TipoEventoSeguimiento;
import mx.edu.tecnm.fletes.unidad.EstatusUnidad;
import mx.edu.tecnm.fletes.unidad.FlotaMapper;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;
import mx.edu.tecnm.fletes.unidad.UnidadResponse;
import mx.edu.tecnm.fletes.unidad.UnidadService;

/**
 * Operación del servicio de flete: asignación (RF-09), seguimiento (RF-10),
 * entrega con evidencia (RF-11), incidencias (RF-14) y disponibilidad de unidades (RF-19).
 * Cada operación cambia el estado del servicio, la bitácora y el estatus de la
 * unidad dentro de una misma transacción.
 */
@Service
@Transactional
public class OperacionServicioService {

    private final ServicioRepository repository;
    private final ServicioService servicioService;
    private final SeguimientoRepository seguimientoRepository;
    private final UnidadService unidadService;
    private final OperadorService operadorService;
    private final MantenimientoService mantenimientoService;
    private final UsuarioActualService usuarioActualService;
    private final Clock clock;

    public OperacionServicioService(ServicioRepository repository, ServicioService servicioService,
            SeguimientoRepository seguimientoRepository, UnidadService unidadService, OperadorService operadorService,
            MantenimientoService mantenimientoService, UsuarioActualService usuarioActualService, Clock clock) {
        this.repository = repository;
        this.servicioService = servicioService;
        this.seguimientoRepository = seguimientoRepository;
        this.unidadService = unidadService;
        this.operadorService = operadorService;
        this.mantenimientoService = mantenimientoService;
        this.usuarioActualService = usuarioActualService;
        this.clock = clock;
    }

    /**
     * Asigna unidad y operador (RF-09). La unidad y el operador se bloquean para
     * evitar que dos asignaciones simultáneas los tomen en el mismo periodo.
     */
    public ServicioResponse asignar(Long servicioId, AsignacionRequest req) {
        ServicioFlete servicio = servicioService.buscarAccesible(servicioId);
        Cotizacion cotizacion = servicio.getCotizacion();
        LocalDateTime inicio = servicio.getFechaCarga();
        LocalDateTime fin = servicio.getFechaEntregaEstimada();

        Unidad unidad = unidadService.buscarParaAsignar(req.unidadId());
        validarUnidad(unidad, cotizacion.getTipoUnidad(), cotizacion.getPesoKg());
        if (repository.unidadOcupada(unidad.getId(), servicio.getId(), ServicioRepository.OCUPAN_RECURSOS, inicio, fin)) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico()
                    + " ya tiene otro servicio asignado que se cruza con " + inicio + " - " + fin);
        }
        if (mantenimientoService.hayMantenimientoEntre(unidad.getId(), inicio.toLocalDate(), fin.toLocalDate())) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico()
                    + " tiene un mantenimiento programado en las fechas del servicio");
        }

        Operador operador = operadorService.buscarParaAsignar(req.operadorId());
        if (!operador.isActivo()) {
            throw new ReglaNegocioException("El operador " + operador.getNombre() + " está desactivado");
        }
        if (!operador.licenciaVigente(fin.toLocalDate())) {
            throw new ReglaNegocioException("La licencia del operador " + operador.getNombre() + " vence el "
                    + operador.getLicenciaVigencia() + ", antes de terminar el servicio");
        }
        if (repository.operadorOcupado(operador.getId(), servicio.getId(), ServicioRepository.OCUPAN_RECURSOS, inicio,
                fin)) {
            throw new ReglaNegocioException("El operador " + operador.getNombre()
                    + " ya tiene otro servicio asignado que se cruza con " + inicio + " - " + fin);
        }

        servicio.asignar(unidad, operador);
        return ServicioResponse.de(servicio);
    }

    /**
     * Registro de seguimiento (RF-10) e incidencias (RF-14), aplicando las
     * transiciones de la figura 6:
     * <ul>
     *   <li>SALIDA: ASIGNADO → EN_TRANSITO; la unidad y su remolque pasan a EN_SERVICIO.</li>
     *   <li>EN_RUTA y LLEGADA: solo con el servicio EN_TRANSITO; no cambian el estado.</li>
     *   <li>INCIDENCIA (con descripción): EN_TRANSITO → INCIDENCIA.</li>
     *   <li>REANUDACION: INCIDENCIA → EN_TRANSITO.</li>
     * </ul>
     */
    public SeguimientoResponse registrarSeguimiento(Long servicioId, SeguimientoRequest req) {
        ServicioFlete servicio = servicioService.buscarAccesible(servicioId);
        switch (req.evento()) {
            case SALIDA -> iniciarViaje(servicio);
            case EN_RUTA, LLEGADA -> {
                if (servicio.getEstado() != EstadoServicio.EN_TRANSITO) {
                    throw new ReglaNegocioException("El evento " + req.evento()
                            + " solo se registra con el servicio EN_TRANSITO; estado actual: " + servicio.getEstado());
                }
            }
            case INCIDENCIA -> {
                if (req.descripcion() == null || req.descripcion().isBlank()) {
                    throw new SolicitudInvalidaException("Una incidencia requiere la descripción de lo ocurrido");
                }
                servicio.registrarIncidencia();
            }
            case REANUDACION -> servicio.reanudar();
            default -> throw new SolicitudInvalidaException("El evento " + req.evento()
                    + " lo registra el sistema al entregar o cancelar el servicio");
        }
        Seguimiento seguimiento = registrar(servicio, req.evento(), req.ubicacion().trim(), req.latitud(),
                req.longitud(), req.descripcion());
        return SeguimientoResponse.de(seguimiento);
    }

    /** La unidad debe estar disponible (no en taller) para salir a ruta. */
    private void iniciarViaje(ServicioFlete servicio) {
        Unidad unidad = servicio.getUnidad();
        if (unidad != null && unidad.getEstatus() != EstatusUnidad.DISPONIBLE) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " no está disponible (estatus "
                    + unidad.getEstatus() + ")");
        }
        servicio.iniciarViaje();
        unidadService.ponerEnServicio(unidad);
    }

    public List<SeguimientoResponse> historial(Long servicioId) {
        servicioService.buscarAccesible(servicioId);
        return seguimientoRepository.findByServicioIdOrderByFechaHoraAscIdAsc(servicioId).stream()
                .map(SeguimientoResponse::de)
                .toList();
    }

    /** RF-11 / CU-06: confirma la entrega con evidencia y libera la unidad. */
    public ServicioResponse entregar(Long servicioId, EntregaRequest req) {
        ServicioFlete servicio = servicioService.buscarAccesible(servicioId);
        LocalDateTime ahora = LocalDateTime.now(clock);
        servicio.confirmarEntrega(ahora, req.recibidoPor().trim(), req.observaciones(), req.evidenciaUrl());
        unidadService.liberar(servicio.getUnidad());
        String ubicacion = req.ubicacion() == null || req.ubicacion().isBlank()
                ? servicio.getCotizacion().getRuta().getDestino()
                : req.ubicacion().trim();
        registrar(servicio, TipoEventoSeguimiento.ENTREGA, ubicacion, null, null,
                "Entregado a " + req.recibidoPor().trim());
        return ServicioResponse.de(servicio);
    }

    /**
     * RF-13: cancela el servicio con un motivo, libera la unidad (y su remolque)
     * si estaba en ruta y registra la CANCELACION en la bitácora. El operador queda
     * libre porque un servicio CANCELADO ya no ocupa recursos.
     */
    public ServicioResponse cancelar(Long servicioId, CancelacionRequest req) {
        ServicioFlete servicio = servicioService.buscarAccesible(servicioId);
        String motivo = req.motivo().trim();
        servicio.cancelar(motivo, LocalDateTime.now(clock));
        if (servicio.getUnidad() != null) {
            unidadService.liberar(servicio.getUnidad());
        }
        List<Seguimiento> historial = seguimientoRepository.findByServicioIdOrderByFechaHoraAscIdAsc(servicioId);
        String ubicacion = historial.isEmpty()
                ? servicio.getCotizacion().getRuta().getOrigen()
                : historial.get(historial.size() - 1).getUbicacion();
        registrar(servicio, TipoEventoSeguimiento.CANCELACION, ubicacion, null, null, motivo);
        return ServicioResponse.de(servicio);
    }

    /** RF-19: unidades libres en el periodo, opcionalmente por tipo y capacidad mínima. */
    @Transactional(readOnly = true)
    public List<UnidadResponse> unidadesDisponibles(LocalDateTime inicio, LocalDateTime fin, TipoUnidad tipo,
            BigDecimal pesoKg) {
        if (!fin.isAfter(inicio)) {
            throw new SolicitudInvalidaException("La fecha hasta debe ser posterior a la fecha desde");
        }
        LocalDate desde = inicio.toLocalDate();
        LocalDate hasta = fin.toLocalDate();
        return repository.unidadesDisponibles(tipo, pesoKg, ServicioRepository.OCUPAN_RECURSOS, inicio, fin, desde, hasta)
                .stream()
                .map(FlotaMapper::toResponse)
                .toList();
    }

    private void validarUnidad(Unidad unidad, TipoUnidad tipoCotizado, BigDecimal pesoKg) {
        if (unidad.esDeBaja() || unidad.getEstatus() == EstatusUnidad.EN_MANTENIMIENTO) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " no puede asignarse (estatus "
                    + unidad.getEstatus() + ")");
        }
        if (unidad.getTipo() != tipoCotizado) {
            throw new ReglaNegocioException("El servicio se cotizó para " + tipoCotizado + " y la unidad "
                    + unidad.getNumEconomico() + " es " + unidad.getTipo());
        }
        if (unidad.getCapacidadKg().compareTo(pesoKg) < 0) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " soporta "
                    + unidad.getCapacidadKg().toPlainString() + " kg y la carga es de " + pesoKg.toPlainString() + " kg");
        }
    }

    private Seguimiento registrar(ServicioFlete servicio, TipoEventoSeguimiento evento, String ubicacion,
            BigDecimal latitud, BigDecimal longitud, String descripcion) {
        String usuario = usuarioActualService.obtener().email();
        return seguimientoRepository.save(new Seguimiento(servicio, LocalDateTime.now(clock), evento, ubicacion,
                latitud, longitud, descripcion, usuario));
    }
}
