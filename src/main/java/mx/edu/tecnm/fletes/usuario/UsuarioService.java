package mx.edu.tecnm.fletes.usuario;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.common.RecursoNoEncontradoException;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponse registrar(RegistroRequest req) {
        String email = UsuarioMapper.normalizarEmail(req.email());
        if (repository.existsByEmail(email)) {
            throw new ReglaNegocioException("Ya existe un usuario con el email " + email);
        }
        Usuario usuario = new Usuario(email, passwordEncoder.encode(req.password()), req.rol());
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
        usuario.setRol(req.rol());
        usuario.setActivo(req.activo());
        return UsuarioMapper.toResponse(usuario);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }
}
