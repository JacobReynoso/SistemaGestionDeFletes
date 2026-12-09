package mx.edu.tecnm.fletes.factura;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Pago de una factura (RF-23). La referencia es obligatoria en una transferencia;
 * si no se indica la fecha, se toma la actual.
 */
public record PagoRequest(
        @NotNull FormaPago formaPago,
        @Size(max = 100) String referencia,
        LocalDateTime fechaPago) {
}
