package mx.edu.tecnm.fletes.cotizacion;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/**
 * Fecha y hora en que se cargará la mercancía (hora local de la empresa).
 */
public record ConfirmarCotizacionRequest(@NotNull LocalDateTime fechaCarga) {
}
