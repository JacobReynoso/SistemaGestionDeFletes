package mx.edu.tecnm.fletes.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.cliente.ClienteService;
import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.common.SolicitudInvalidaException;
import mx.edu.tecnm.fletes.operador.OperadorService;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ClienteService clienteService;
    private final OperadorService operadorService;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder, ClienteService clienteService,
            OperadorService operadorService) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.clienteService = clienteService;
        this.operadorService = operadorService;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        String email = UsuarioMapper.normalizarEmail(req.email());
        if (repository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el email " + email);
        }
        validarVinculo(req.rol(), req.clienteId(), req.operadorId(), null);
        Usuario usuario = new Usuario(email, passwordEncoder.encode(req.password()), req.rol(), req.clienteId(),
                req.operadorId());
        return UsuarioMapper.toResponse(repository.save(usuario));
    }

    public Page<UsuarioResponse> listar(Pageable pageable) {
        return repository.findAll(pageable).map(UsuarioMapper::toResponse);
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioMapper.toResponse(buscar(id));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario usuario = buscar(id);
        validarVinculo(req.rol(), req.clienteId(), req.operadorId(), id);
        usuario.cambiarRol(req.rol(), req.clienteId(), req.operadorId());
        usuario.setActivo(req.activo());
        return UsuarioMapper.toResponse(usuario);
    }

    /**
     * Un CLIENTE debe estar ligado a un cliente activo y un OPERADOR a un operador
     * activo que no tenga ya otro usuario; los demás roles no se ligan a ninguno.
     */
    private void validarVinculo(Rol rol, Long clienteId, Long operadorId, Long usuarioId) {
        switch (rol) {
            case CLIENTE -> {
                if (clienteId == null || operadorId != null) {
                    throw new SolicitudInvalidaException("El rol CLIENTE requiere clienteId y no admite operadorId");
                }
                if (!clienteService.buscar(clienteId).isActivo()) {
                    throw new ReglaNegocioException("El cliente " + clienteId + " está desactivado");
                }
            }
            case OPERADOR -> {
                if (operadorId == null || clienteId != null) {
                    throw new SolicitudInvalidaException("El rol OPERADOR requiere operadorId y no admite clienteId");
                }
                if (!operadorService.buscar(operadorId).isActivo()) {
                    throw new ReglaNegocioException("El operador " + operadorId + " está desactivado");
                }
                if (repository.existsByOperadorIdAndIdNot(operadorId, usuarioId == null ? -1L : usuarioId)) {
                    throw new ReglaNegocioException("El operador " + operadorId + " ya tiene un usuario asignado");
                }
            }
            default -> {
                if (clienteId != null || operadorId != null) {
                    throw new SolicitudInvalidaException("El rol " + rol + " no se vincula con un cliente ni con un operador");
                }
            }
        }
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
