package mx.edu.tecnm.fletes.unidad;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class RemolqueService {

    private final RemolqueRepository repository;
    private final UnidadService unidadService;

    public RemolqueService(RemolqueRepository repository, UnidadService unidadService) {
        this.repository = repository;
        this.unidadService = unidadService;
    }

    public Page<RemolqueResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(FlotaMapper::toResponse);
    }

    public RemolqueResponse obtener(Long id) {
        return FlotaMapper.toResponse(buscar(id));
    }

    @Transactional
    public RemolqueResponse crear(RemolqueRequest req) {
        String numEconomico = FlotaMapper.normalizar(req.numEconomico());
        if (repository.existsByNumEconomico(numEconomico)) {
            throw new ReglaNegocioException("Ya existe un remolque con el número económico " + numEconomico);
        }
        Remolque remolque = new Remolque(numEconomico, FlotaMapper.normalizar(req.placas()), req.tipo(),
                req.capacidadKg());
        remolque.asignarA(resolverUnidad(req.unidadId(), null));
        return FlotaMapper.toResponse(repository.save(remolque));
    }

    @Transactional
    public RemolqueResponse actualizar(Long id, RemolqueRequest req) {
        Remolque remolque = buscar(id);
        String numEconomico = FlotaMapper.normalizar(req.numEconomico());
        if (repository.existsByNumEconomicoAndIdNot(numEconomico, id)) {
            throw new ReglaNegocioException("Ya existe otro remolque con el número económico " + numEconomico);
        }
        if (remolque.getEstatus() == EstatusUnidad.BAJA && req.unidadId() != null) {
            throw new ReglaNegocioException("Un remolque dado de baja no puede asignarse a una unidad");
        }
        remolque.actualizarDatos(numEconomico, FlotaMapper.normalizar(req.placas()), req.tipo(), req.capacidadKg());
        remolque.asignarA(resolverUnidad(req.unidadId(), id));
        return FlotaMapper.toResponse(remolque);
    }

    @Transactional
    public void darDeBaja(Long id) {
        Remolque remolque = buscar(id);
        if (remolque.getEstatus() == EstatusUnidad.EN_SERVICIO) {
            throw new ReglaNegocioException("No se puede dar de baja un remolque que está en servicio");
        }
        remolque.darDeBaja();
    }

    /**
     * Reglas de asignación (RF-16): solo un tractocamión activo puede arrastrar
     * remolque, y cada tractocamión arrastra como máximo uno.
     */
    private Unidad resolverUnidad(Long unidadId, Long remolqueId) {
        if (unidadId == null) {
            return null;
        }
        Unidad unidad = unidadService.buscar(unidadId);
        if (unidad.getTipo() != TipoUnidad.TRACTOCAMION) {
            throw new ReglaNegocioException("Solo un tractocamión puede arrastrar un remolque; la unidad "
                    + unidad.getNumEconomico() + " es " + unidad.getTipo());
        }
        if (unidad.esDeBaja()) {
            throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico() + " está dada de baja");
        }
        repository.findByUnidadId(unidadId)
                .filter(otro -> !otro.getId().equals(remolqueId))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("La unidad " + unidad.getNumEconomico()
                            + " ya arrastra el remolque " + otro.getNumEconomico());
                });
        return unidad;
    }

    private Remolque buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Remolque", id));
    }
}
