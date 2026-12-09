package mx.edu.tecnm.fletes.servicio;

import java.util.List;

import mx.edu.tecnm.fletes.seguimiento.SeguimientoResponse;

/**
 * Estado del servicio con su historial de seguimiento (lo que consulta el
 * cliente en el último paso de la figura 5).
 */
public record ServicioDetalleResponse(ServicioResponse servicio, List<SeguimientoResponse> seguimiento) {
}
