package mx.edu.tecnm.fletes.operador;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class OperadorService {

    private final OperadorRepository repository;
    private final Clock clock;

    public OperadorService(OperadorRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Page<OperadorResponse> listar(boolean activo, Pageable pageable) {
        LocalDate hoy = LocalDate.now(clock);
        return repository.findByActivo(activo, pageable).map(o -> OperadorMapper.toResponse(o, hoy));
    }

    public OperadorResponse obtener(Long id) {
        return OperadorMapper.toResponse(buscar(id), LocalDate.now(clock));
    }

    @Transactional
    public OperadorResponse crear(OperadorRequest req) {
        String licencia = OperadorMapper.normalizar(req.licenciaNumero());
        if (repository.existsByLicenciaNumero(licencia)) {
            throw new ReglaNegocioException("Ya existe un operador con la licencia " + licencia);
        }
        Operador operador = new Operador(req.nombre().trim(), licencia, OperadorMapper.normalizar(req.licenciaTipo()),
                req.licenciaVigencia(), req.telefono());
        return OperadorMapper.toResponse(repository.save(operador), LocalDate.now(clock));
    }

    @Transactional
    public OperadorResponse actualizar(Long id, OperadorRequest req) {
        Operador operador = buscar(id);
        String licencia = OperadorMapper.normalizar(req.licenciaNumero());
        if (repository.existsByLicenciaNumeroAndIdNot(licencia, id)) {
            throw new ReglaNegocioException("Ya existe otro operador con la licencia " + licencia);
        }
        operador.actualizarDatos(req.nombre().trim(), licencia, OperadorMapper.normalizar(req.licenciaTipo()),
                req.licenciaVigencia(), req.telefono());
        return OperadorMapper.toResponse(operador, LocalDate.now(clock));
    }

    @Transactional
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    /**
     * Alerta de licencias (RF-17): operadores activos cuya licencia vence dentro
     * de los próximos {@code dias} días o que ya está vencida.
     */
    public List<OperadorResponse> licenciasPorVencer(int dias) {
        if (dias < 0) {
            throw new ReglaNegocioException("El número de días debe ser cero o positivo");
        }
        LocalDate hoy = LocalDate.now(clock);
        return repository.findByActivoTrueAndLicenciaVigenciaLessThanEqualOrderByLicenciaVigenciaAsc(hoy.plusDays(dias))
                .stream()
                .map(o -> OperadorMapper.toResponse(o, hoy))
                .toList();
    }

    /** Operador con bloqueo de escritura, para la asignación a un servicio. */
    @Transactional
    public Operador buscarParaAsignar(Long id) {
        return repository.bloquearPorId(id).orElseThrow(() -> new RecursoNoEncontradoException("Operador", id));
    }

    /** Uso interno del módulo de servicios (asignación). */
    public Operador buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Operador", id));
    }
}
