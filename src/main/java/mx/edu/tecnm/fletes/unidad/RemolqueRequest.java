package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Datos de un remolque. {@code unidadId} es opcional: si se indica, el
 * remolque queda asignado a ese tractocamión; si es nulo, queda libre.
 */
public record RemolqueRequest(
        @NotBlank @Size(max = 20) String numEconomico,
        @NotBlank @Size(min = 5, max = 10) String placas,
        @NotNull TipoRemolque tipo,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal capacidadKg,
        Long unidadId) {
}
