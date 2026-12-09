package mx.edu.tecnm.fletes.ruta;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class RutaService {

    private final RutaRepository repository;

    public RutaService(RutaRepository repository) {
        this.repository = repository;
    }

    public Page<RutaResponse> listar(boolean activo, Pageable pageable) {
        return repository.findByActivo(activo, pageable).map(RutaResponse::de);
    }

    public RutaResponse obtener(Long id) {
        return RutaResponse.de(buscar(id));
    }

    @Transactional
    public RutaResponse crear(RutaRequest req) {
        String origen = req.origen().trim();
        String destino = req.destino().trim();
        validarRuta(origen, destino, null);
        return RutaResponse.de(repository.save(new Ruta(origen, destino, req.distanciaKm(), req.tiempoEstimadoHoras())));
    }

    @Transactional
    public RutaResponse actualizar(Long id, RutaRequest req) {
        Ruta ruta = buscar(id);
        String origen = req.origen().trim();
        String destino = req.destino().trim();
        validarRuta(origen, destino, id);
        ruta.actualizarDatos(origen, destino, req.distanciaKm(), req.tiempoEstimadoHoras());
        return RutaResponse.de(ruta);
    }

    /** Baja lógica: la ruta conserva sus tarifas e historial, pero ya no se cotiza. */
    @Transactional
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    /** Ruta activa entre dos ciudades (sin distinguir mayúsculas), para cotizar. */
    public Ruta buscarActiva(String origen, String destino) {
        return repository.findByOrigenIgnoreCaseAndDestinoIgnoreCase(origen.trim(), destino.trim())
                .filter(Ruta::isActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe una ruta activa de " + origen.trim()
                        + " a " + destino.trim()));
    }

    /** Uso interno de tarifas y cotizaciones. */
    public Ruta buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Ruta", id));
    }

    /** Origen y destino distintos, y la pareja es única (sin distinguir mayúsculas). */
    private void validarRuta(String origen, String destino, Long id) {
        if (origen.equalsIgnoreCase(destino)) {
            throw new ReglaNegocioException("El origen y el destino de la ruta deben ser distintos");
        }
        repository.findByOrigenIgnoreCaseAndDestinoIgnoreCase(origen, destino)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new ReglaNegocioException("Ya existe la ruta " + existente.getOrigen() + " - "
                            + existente.getDestino());
                });
    }
}
