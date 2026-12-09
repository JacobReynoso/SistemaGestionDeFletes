package mx.edu.tecnm.fletes.seguimiento;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Registro de seguimiento (RF-10, RF-14). {@code evento} admite SALIDA, EN_RUTA,
 * LLEGADA, INCIDENCIA o REANUDACION; la descripción es obligatoria en una incidencia.
 */
public record SeguimientoRequest(
        @NotNull TipoEventoSeguimiento evento,
        @NotBlank @Size(max = 150) String ubicacion,
        @DecimalMin("-90") @DecimalMax("90") BigDecimal latitud,
        @DecimalMin("-180") @DecimalMax("180") BigDecimal longitud,
        @Size(max = 500) String descripcion) {
}
