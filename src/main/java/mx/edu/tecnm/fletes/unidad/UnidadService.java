package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class UnidadService {

    private final UnidadRepository repository;
    private final RemolqueRepository remolqueRepository;

    public UnidadService(UnidadRepository repository, RemolqueRepository remolqueRepository) {
        this.repository = repository;
        this.remolqueRepository = remolqueRepository;
    }

    public Page<UnidadResponse> listar(TipoUnidad tipo, EstatusUnidad estatus, Pageable pageable) {
        return repository.buscar(tipo, estatus, pageable).map(FlotaMapper::toResponse);
    }

    public UnidadResponse obtener(Long id) {
        return FlotaMapper.toResponse(buscar(id));
    }

    @Transactional
    public UnidadResponse crear(UnidadRequest req) {
        String numEconomico = FlotaMapper.normalizar(req.numEconomico());
        String placas = FlotaMapper.normalizar(req.placas());
        if (repository.existsByNumEconomico(numEconomico)) {
            throw new ReglaNegocioException("Ya existe una unidad con el número económico " + numEconomico);
        }
        if (repository.existsByPlacas(placas)) {
            throw new ReglaNegocioException("Ya existe una unidad con las placas " + placas);
        }
        Unidad unidad = new Unidad(numEconomico, placas, req.marca().trim(), req.modelo().trim(), req.anio(),
                req.tipo(), req.capacidadKg());
        return FlotaMapper.toResponse(repository.save(unidad));
    }

    @Transactional
    public UnidadResponse actualizar(Long id, UnidadRequest req) {
        Unidad unidad = buscar(id);
        String numEconomico = FlotaMapper.normalizar(req.numEconomico());
        String placas = FlotaMapper.normalizar(req.placas());
        if (repository.existsByNumEconomicoAndIdNot(numEconomico, id)) {
            throw new ReglaNegocioException("Ya existe otra unidad con el número económico " + numEconomico);
        }
        if (repository.existsByPlacasAndIdNot(placas, id)) {
            throw new ReglaNegocioException("Ya existe otra unidad con las placas " + placas);
        }
        if (req.tipo() != TipoUnidad.TRACTOCAMION && remolqueRepository.findByUnidadId(id).isPresent()) {
            throw new ReglaNegocioException("La unidad tiene un remolque asignado; solo puede ser tractocamión");
        }
        unidad.actualizarDatos(numEconomico, placas, req.marca().trim(), req.modelo().trim(), req.anio(), req.tipo(),
                req.capacidadKg());
        return FlotaMapper.toResponse(unidad);
    }

    /**
     * Baja lógica: la unidad conserva su historial. Si arrastraba un remolque, este queda libre.
     */
    @Transactional
    public void darDeBaja(Long id) {
        Unidad unidad = buscar(id);
        if (unidad.getEstatus() == EstatusUnidad.EN_SERVICIO) {
            throw new ReglaNegocioException("No se puede dar de baja una unidad que está en servicio");
        }
        remolqueRepository.findByUnidadId(id).ifPresent(r -> r.asignarA(null));
        unidad.cambiarEstatus(EstatusUnidad.BAJA);
    }

    /** La flota tiene al menos una unidad activa de ese tipo capaz de llevar el peso indicado. */
    public boolean hayCapacidad(TipoUnidad tipo, BigDecimal pesoKg) {
        return repository.existsByTipoAndCapacidadKgGreaterThanEqualAndEstatusNot(tipo, pesoKg, EstatusUnidad.BAJA);
    }

    /** Unidad con bloqueo de escritura, para la asignación a un servicio. */
    @Transactional
    public Unidad buscarParaAsignar(Long id) {
        return repository.bloquearPorId(id).orElseThrow(() -> new RecursoNoEncontradoException("Unidad", id));
    }

    /** Al salir a ruta, la unidad y el remolque que arrastra pasan a EN_SERVICIO. */
    @Transactional
    public void ponerEnServicio(Unidad unidad) {
        unidad.cambiarEstatus(EstatusUnidad.EN_SERVICIO);
        remolqueRepository.findByUnidadId(unidad.getId()).ifPresent(r -> r.cambiarEstatus(EstatusUnidad.EN_SERVICIO));
    }

    /** Al terminar o cancelar el viaje, la unidad y su remolque vuelven a DISPONIBLE. */
    @Transactional
    public void liberar(Unidad unidad) {
        if (unidad.getEstatus() == EstatusUnidad.EN_SERVICIO) {
            unidad.cambiarEstatus(EstatusUnidad.DISPONIBLE);
        }
        remolqueRepository.findByUnidadId(unidad.getId())
                .filter(r -> r.getEstatus() == EstatusUnidad.EN_SERVICIO)
                .ifPresent(r -> r.cambiarEstatus(EstatusUnidad.DISPONIBLE));
    }

    /** Uso interno de otros módulos (mantenimientos, servicios). */
    public Unidad buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Unidad", id));
    }
}
