package mx.edu.tecnm.fletes.factura;

import jakarta.validation.constraints.NotNull;

public record FacturaRequest(@NotNull Long servicioId) {
}
