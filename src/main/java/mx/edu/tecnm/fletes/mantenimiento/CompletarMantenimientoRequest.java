package mx.edu.tecnm.fletes.mantenimiento;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Registro del mantenimiento realizado: kilometraje de la unidad y costo final.
 */
public record CompletarMantenimientoRequest(
        @NotNull @PositiveOrZero Integer kilometraje,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal costo) {
}
