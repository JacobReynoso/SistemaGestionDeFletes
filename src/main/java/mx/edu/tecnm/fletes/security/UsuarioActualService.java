package mx.edu.tecnm.fletes.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import mx.edu.tecnm.fletes.usuario.Usuario;
import mx.edu.tecnm.fletes.usuario.UsuarioRepository;

@Service
public class UsuarioActualService {

    private final UsuarioRepository repository;

    public UsuarioActualService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public UsuarioActual obtener() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null || !autenticacion.isAuthenticated()) {
            throw new AuthenticationCredentialsNotFoundException("No hay un usuario autenticado");
        }
        Usuario u = repository.findByEmail(autenticacion.getName())
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException("Usuario no encontrado"));
        return new UsuarioActual(u.getId(), u.getEmail(), u.getRol(), u.getClienteId(), u.getOperadorId());
    }
}
