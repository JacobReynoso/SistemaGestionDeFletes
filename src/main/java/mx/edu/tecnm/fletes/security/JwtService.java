package mx.edu.tecnm.fletes.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import mx.edu.tecnm.fletes.usuario.Rol;

/**
 * Emite y valida los tokens JWT firmados con HMAC-SHA.
 */
@Service
public class JwtService {

    private final SecretKey clave;
    private final Duration expiracion;

    public JwtService(JwtProperties properties) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.expiracion = Duration.ofMinutes(properties.expiracionMinutos());
    }

    public String generarToken(String email, Rol rol) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol.name())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(expiracion)))
                .signWith(clave)
                .compact();
    }

    /**
     * Devuelve el email del token si la firma es válida y no ha expirado.
     */
    public Optional<String> extraerEmail(String token) {
        try {
            return Optional.ofNullable(Jwts.parser()
                    .verifyWith(clave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject());
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public long getExpiracionSegundos() {
        return expiracion.toSeconds();
    }
}
