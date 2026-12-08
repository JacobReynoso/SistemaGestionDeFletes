package mx.edu.tecnm.fletes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import mx.edu.tecnm.fletes.usuario.Rol;
import mx.edu.tecnm.fletes.usuario.Usuario;
import mx.edu.tecnm.fletes.usuario.UsuarioMapper;
import mx.edu.tecnm.fletes.usuario.UsuarioRepository;

/**
 * Crea el primer administrador si la base de datos no tiene ninguno, para que
 * siempre exista un usuario capaz de registrar a los demás.
 */
@Component
public class AdminInicialRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInicialRunner.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties admin;

    public AdminInicialRunner(UsuarioRepository repository, PasswordEncoder passwordEncoder, AdminProperties admin) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.admin = admin;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (repository.existsByRol(Rol.ADMIN)) {
            return;
        }
        String email = UsuarioMapper.normalizarEmail(admin.email());
        repository.save(new Usuario(email, passwordEncoder.encode(admin.password()), Rol.ADMIN));
        log.info("Administrador inicial creado: {}", email);
    }
}
