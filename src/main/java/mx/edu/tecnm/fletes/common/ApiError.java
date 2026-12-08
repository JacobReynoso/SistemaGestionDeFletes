package mx.edu.tecnm.fletes.common;

import java.time.Instant;

import org.springframework.http.HttpStatusCode;

/**
 * Formato uniforme de error de la API (RNF-07).
 */
public record ApiError(Instant timestamp, int status, String message, String path) {

    public static ApiError of(HttpStatusCode status, String message, String path) {
        return new ApiError(Instant.now(), status.value(), message, path);
    }
}
