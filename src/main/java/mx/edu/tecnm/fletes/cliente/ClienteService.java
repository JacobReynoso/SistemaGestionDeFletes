package mx.edu.tecnm.fletes.cliente;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public Page<ClienteResponse> listar(boolean activo, Pageable pageable) {
        return repository.findByActivo(activo, pageable).map(ClienteMapper::toResponse);
    }

    public ClienteResponse obtener(Long id) {
        return ClienteMapper.toResponse(buscar(id));
    }

    @Transactional
    public ClienteResponse crear(ClienteRequest req) {
        String rfc = ClienteMapper.normalizarRfc(req.rfc());
        if (repository.existsByRfc(rfc)) {
            throw new ReglaNegocioException("Ya existe un cliente con el RFC " + rfc);
        }
        return ClienteMapper.toResponse(repository.save(ClienteMapper.toEntity(req)));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest req) {
        Cliente cliente = buscar(id);
        String rfc = ClienteMapper.normalizarRfc(req.rfc());
        if (repository.existsByRfcAndIdNot(rfc, id)) {
            throw new ReglaNegocioException("Ya existe otro cliente con el RFC " + rfc);
        }
        ClienteMapper.actualizar(cliente, req);
        return ClienteMapper.toResponse(cliente);
    }

    /**
     * Baja lógica: el cliente se conserva por su historial de cotizaciones y servicios.
     */
    @Transactional
    public void desactivar(Long id) {
        buscar(id).desactivar();
    }

    /** Uso interno de otros módulos (usuarios, cotizaciones). */
    public Cliente buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente", id));
    }
}
