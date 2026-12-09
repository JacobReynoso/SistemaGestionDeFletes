package mx.edu.tecnm.fletes.reporte;

import java.math.BigDecimal;

import mx.edu.tecnm.fletes.unidad.TipoUnidad;

/**
 * Uso de una unidad en el periodo: servicios realizados (entregados o facturados),
 * kilómetros recorridos y horas en servicio (de la SALIDA a la entrega real).
 */
public record UsoUnidadResponse(
        Long unidadId,
        String numEconomico,
        TipoUnidad tipo,
        long servicios,
        BigDecimal kilometros,
        BigDecimal horasEnServicio) {
}
