package mx.edu.tecnm.fletes.tarifa;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.ruta.RutaService;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

@Service
@Transactional(readOnly = true)
public class TarifaService {

    private final TarifaRepository repository;
    private final RutaService rutaService;
    private final Clock clock;

    public TarifaService(TarifaRepository repository, RutaService rutaService, Clock clock) {
        this.repository = repository;
        this.rutaService = rutaService;
        this.clock = clock;
    }

    public Page<TarifaResponse> listar(Long rutaId, TipoUnidad tipoUnidad, Pageable pageable) {
        return repository.buscar(rutaId, tipoUnidad, pageable).map(TarifaResponse::de);
    }

    public TarifaResponse obtener(Long id) {
        return TarifaResponse.de(buscar(id));
    }

    /** Tarifa vigente para una ruta y tipo de unidad en la fecha indicada (por defecto, hoy). */
    public TarifaResponse vigente(Long rutaId, TipoUnidad tipoUnidad, LocalDate fecha) {
        return TarifaResponse.de(buscarVigente(rutaId, tipoUnidad, fecha == null ? LocalDate.now(clock) : fecha));
    }

    /** Uso interno del cálculo de cotizaciones. */
    public Tarifa buscarVigente(Long rutaId, TipoUnidad tipoUnidad, LocalDate fecha) {
        return repository
                .findFirstByRutaIdAndTipoUnidadAndVigenteDesdeLessThanEqualOrderByVigenteDesdeDesc(rutaId, tipoUnidad, fecha)
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay tarifa vigente para la ruta " + rutaId
                        + " y el tipo de unidad " + tipoUnidad + " al " + fecha));
    }

    /** Tarifa vigente si existe, sin lanzar excepción (selección automática del tipo de unidad). */
    public Optional<Tarifa> buscarVigenteOpcional(Long rutaId, TipoUnidad tipoUnidad, LocalDate fecha) {
        return repository.findFirstByRutaIdAndTipoUnidadAndVigenteDesdeLessThanEqualOrderByVigenteDesdeDesc(rutaId,
                tipoUnidad, fecha);
    }

    @Transactional
    public TarifaResponse crear(TarifaRequest req) {
        Ruta ruta = rutaActiva(req.rutaId());
        if (repository.existsByRutaIdAndTipoUnidadAndVigenteDesde(req.rutaId(), req.tipoUnidad(), req.vigenteDesde())) {
            throw new ReglaNegocioException("Ya existe una tarifa para esa ruta y tipo de unidad con vigencia desde "
                    + req.vigenteDesde());
        }
        Tarifa tarifa = new Tarifa(ruta, req.tipoUnidad(), req.precioPorKm(), req.precioBase(), req.vigenteDesde());
        return TarifaResponse.de(repository.save(tarifa));
    }

    @Transactional
    public TarifaResponse actualizar(Long id, TarifaRequest req) {
        Tarifa tarifa = buscar(id);
        Ruta ruta = rutaActiva(req.rutaId());
        if (repository.existsByRutaIdAndTipoUnidadAndVigenteDesdeAndIdNot(req.rutaId(), req.tipoUnidad(),
                req.vigenteDesde(), id)) {
            throw new ReglaNegocioException("Ya existe otra tarifa para esa ruta y tipo de unidad con vigencia desde "
                    + req.vigenteDesde());
        }
        tarifa.actualizarDatos(ruta, req.tipoUnidad(), req.precioPorKm(), req.precioBase(), req.vigenteDesde());
        return TarifaResponse.de(tarifa);
    }

    @Transactional
    public void eliminar(Long id) {
        repository.delete(buscar(id));
    }

    private Ruta rutaActiva(Long rutaId) {
        Ruta ruta = rutaService.buscar(rutaId);
        if (!ruta.isActivo()) {
            throw new ReglaNegocioException("La ruta " + rutaId + " está desactivada");
        }
        return ruta;
    }

    private Tarifa buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Tarifa", id));
    }
}
