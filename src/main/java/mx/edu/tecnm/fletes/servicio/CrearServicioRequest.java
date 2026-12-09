package mx.edu.tecnm.fletes.servicio;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/**
 * Alta de un servicio con {@code POST /servicios} (tabla §8): equivale a confirmar
 * la cotización indicada con la fecha y hora de carga.
 */
public record CrearServicioRequest(@NotNull Long cotizacionId, @NotNull LocalDateTime fechaCarga) {
}
