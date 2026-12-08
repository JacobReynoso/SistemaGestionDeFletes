package mx.edu.tecnm.fletes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Credenciales del administrador inicial ({@code app.admin.*}).
 */
@ConfigurationProperties(prefix = "app.admin")
public record AdminProperties(String email, String password) {
}
