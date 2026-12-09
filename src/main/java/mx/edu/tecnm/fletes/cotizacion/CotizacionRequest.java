package mx.edu.tecnm.fletes.cotizacion;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

/**
 * Solicitud de cotización (RF-05). {@code clienteId} lo indica el despachador;
 * para un usuario CLIENTE se toma de su cuenta. {@code tipoUnidad} es opcional.
 */
public record CotizacionRequest(
        Long clienteId,
        @NotBlank @Size(max = 120) String origen,
        @NotBlank @Size(max = 120) String destino,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal pesoKg,
        @NotNull TipoCarga tipoCarga,
        TipoUnidad tipoUnidad) {
}
