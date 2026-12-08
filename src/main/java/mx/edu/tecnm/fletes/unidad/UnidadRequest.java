package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UnidadRequest(
        @NotBlank @Size(max = 20) String numEconomico,
        @NotBlank @Size(min = 5, max = 10) String placas,
        @NotBlank @Size(max = 60) String marca,
        @NotBlank @Size(max = 60) String modelo,
        @NotNull @Min(1990) @Max(2100) Integer anio,
        @NotNull TipoUnidad tipo,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal capacidadKg) {
}
