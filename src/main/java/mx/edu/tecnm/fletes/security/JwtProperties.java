package mx.edu.tecnm.fletes.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración del token JWT ({@code app.jwt.*}).
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expiracionMinutos) {
}
