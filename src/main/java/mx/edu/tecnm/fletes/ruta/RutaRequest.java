package mx.edu.tecnm.fletes.ruta;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RutaRequest(
        @NotBlank @Size(max = 120) String origen,
        @NotBlank @Size(max = 120) String destino,
        @NotNull @Positive @Digits(integer = 6, fraction = 2) BigDecimal distanciaKm,
        @NotNull @Positive @Digits(integer = 3, fraction = 2) BigDecimal tiempoEstimadoHoras) {
}
