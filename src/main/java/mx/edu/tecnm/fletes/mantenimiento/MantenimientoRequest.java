package mx.edu.tecnm.fletes.mantenimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record MantenimientoRequest(
        @NotNull Long unidadId,
        @NotNull TipoMantenimiento tipo,
        @NotBlank @Size(max = 255) String descripcion,
        @NotNull LocalDate fechaProgramada,
        @PositiveOrZero Integer kilometraje,
        @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal costo) {
}
