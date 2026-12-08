package mx.edu.tecnm.fletes.security;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import mx.edu.tecnm.fletes.usuario.Usuario;
import mx.edu.tecnm.fletes.usuario.UsuarioMapper;
import mx.edu.tecnm.fletes.usuario.UsuarioRepository;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UsuarioRepository usuarioRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    /**
     * Valida email y contraseña (BCrypt) y emite el JWT. Si las credenciales no son
     * válidas, Spring Security lanza una AuthenticationException que se traduce a 401.
     */
    public LoginResponse login(LoginRequest req) {
        String email = UsuarioMapper.normalizarEmail(req.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
        Usuario usuario = usuarioRepository.findByEmail(email).orElseThrow();
        String token = jwtService.generarToken(usuario.getEmail(), usuario.getRol());
        return new LoginResponse(token, "Bearer", jwtService.getExpiracionSegundos(), usuario.getEmail(),
                usuario.getRol());
    }
}
