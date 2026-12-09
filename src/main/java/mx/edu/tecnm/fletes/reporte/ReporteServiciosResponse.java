package mx.edu.tecnm.fletes.reporte;

import java.time.LocalDate;
import java.util.Map;

import mx.edu.tecnm.fletes.servicio.EstadoServicio;

/**
 * Servicios cuya fecha de carga cae en el periodo, por estado. Incluye todos los
 * estados, con cero los que no tienen servicios.
 */
public record ReporteServiciosResponse(LocalDate desde, LocalDate hasta, long total,
        Map<EstadoServicio, Long> porEstado) {
}
