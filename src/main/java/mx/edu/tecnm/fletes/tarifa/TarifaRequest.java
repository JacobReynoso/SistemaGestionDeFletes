package mx.edu.tecnm.fletes.tarifa;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

public record TarifaRequest(
        @NotNull Long rutaId,
        @NotNull TipoUnidad tipoUnidad,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal precioPorKm,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal precioBase,
        @NotNull LocalDate vigenteDesde) {
}
