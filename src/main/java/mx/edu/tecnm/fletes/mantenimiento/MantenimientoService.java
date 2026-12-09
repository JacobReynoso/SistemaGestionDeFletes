package mx.edu.tecnm.fletes.mantenimiento;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.unidad.EstatusUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;
import mx.edu.tecnm.fletes.unidad.UnidadService;

/**
 * Programación y registro de mantenimientos (RF-18). Iniciar, completar o
 * cancelar un mantenimiento actualiza también el estatus de la unidad en la
 * misma transacción.
 */
@Service
@Transactional(readOnly = true)
public class MantenimientoService {

    private final MantenimientoRepository repository;
    private final UnidadService unidadService;
    private final Clock clock;

    public MantenimientoService(MantenimientoRepository repository, UnidadService unidadService, Clock clock) {
        this.repository = repository;
        this.unidadService = unidadService;
        this.clock = clock;
    }

    public Page<MantenimientoResponse> listar(Long unidadId, Pageable pageable) {
        Page<Mantenimiento> pagina = unidadId == null
                ? repository.findAll(pageable)
                : repository.findByUnidadId(unidadId, pageable);
        return pagina.map(MantenimientoResponse::de);
    }

    public MantenimientoResponse obtener(Long id) {
        return MantenimientoResponse.de(buscar(id));
    }

    /** Mantenimientos PROGRAMADOS con fecha dentro de los próximos días (o atrasados). */
    public List<MantenimientoResponse> proximos(int dias) {
        if (dias < 0) {
            throw new ReglaNegocioException("El número de días debe ser cero o positivo");
        }
        LocalDate limite = LocalDate.now(clock).plusDays(dias);
        return repository
                .findByEstadoAndFechaProgramadaLessThanEqualOrderByFechaProgramadaAsc(EstadoMantenimiento.PROGRAMADO, limite)
                .stream()
                .map(MantenimientoResponse::de)
                .toList();
    }

    /** ¿La unidad tiene un mantenimiento programado o en proceso entre esas fechas? */
    public boolean hayMantenimientoEntre(Long unidadId, LocalDate desde, LocalDate hasta) {
        return repository.existsByUnidadIdAndEstadoInAndFechaProgramadaBetween(unidadId,
                List.of(EstadoMantenimiento.PROGRAMADO, EstadoMantenimiento.EN_PROCESO), desde, hasta);
    }

    @Transactional
    public MantenimientoResponse programar(MantenimientoRequest req) {
        Unidad unidad = unidadService.buscar(req.unidadId());
        if (unidad.esDeBaja()) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " está dada de baja");
        }
        Mantenimiento mantenimiento = new Mantenimiento(unidad, req.tipo(), req.descripcion().trim(),
                req.fechaProgramada(), req.kilometraje(), req.costo());
        return MantenimientoResponse.de(repository.save(mantenimiento));
    }

    @Transactional
    public MantenimientoResponse actualizar(Long id, MantenimientoRequest req) {
        Mantenimiento mantenimiento = buscar(id);
        if (!mantenimiento.getUnidad().getId().equals(req.unidadId())) {
            throw new ReglaNegocioException("No se puede cambiar la unidad de un mantenimiento; cancélelo y programe otro");
        }
        mantenimiento.reprogramar(req.tipo(), req.descripcion().trim(), req.fechaProgramada(), req.kilometraje(),
                req.costo());
        return MantenimientoResponse.de(mantenimiento);
    }

    /** La unidad entra al taller: deja de estar disponible para asignarse a servicios. */
    @Transactional
    public MantenimientoResponse iniciar(Long id) {
        Mantenimiento mantenimiento = buscar(id);
        Unidad unidad = mantenimiento.getUnidad();
        if (unidad.getEstatus() == EstatusUnidad.EN_SERVICIO) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico()
                    + " está en servicio; no puede entrar a mantenimiento");
        }
        if (unidad.esDeBaja()) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " está dada de baja");
        }
        mantenimiento.iniciar();
        unidad.cambiarEstatus(EstatusUnidad.EN_MANTENIMIENTO);
        return MantenimientoResponse.de(mantenimiento);
    }

    @Transactional
    public MantenimientoResponse completar(Long id, CompletarMantenimientoRequest req) {
        Mantenimiento mantenimiento = buscar(id);
        mantenimiento.completar(req.kilometraje(), req.costo());
        liberarUnidadSiCorresponde(mantenimiento);
        return MantenimientoResponse.de(mantenimiento);
    }

    @Transactional
    public MantenimientoResponse cancelar(Long id) {
        Mantenimiento mantenimiento = buscar(id);
        mantenimiento.cancelar();
        liberarUnidadSiCorresponde(mantenimiento);
        return MantenimientoResponse.de(mantenimiento);
    }

    @Transactional
    public void eliminar(Long id) {
        Mantenimiento mantenimiento = buscar(id);
        if (mantenimiento.getEstado() != EstadoMantenimiento.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede eliminar un mantenimiento PROGRAMADO; los demás forman parte del historial");
        }
        repository.delete(mantenimiento);
    }

    /** La unidad vuelve a estar disponible si no tiene otro mantenimiento en proceso. */
    private void liberarUnidadSiCorresponde(Mantenimiento mantenimiento) {
        Unidad unidad = mantenimiento.getUnidad();
        boolean otroEnProceso = repository.existsByUnidadIdAndEstadoAndIdNot(unidad.getId(),
                EstadoMantenimiento.EN_PROCESO, mantenimiento.getId());
        if (unidad.getEstatus() == EstatusUnidad.EN_MANTENIMIENTO && !otroEnProceso) {
            unidad.cambiarEstatus(EstatusUnidad.DISPONIBLE);
        }
    }

    private Mantenimiento buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Mantenimiento", id));
    }
}
