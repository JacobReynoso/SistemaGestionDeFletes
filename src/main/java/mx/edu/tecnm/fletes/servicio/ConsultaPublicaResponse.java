package mx.edu.tecnm.fletes.servicio;

import java.time.LocalDateTime;
import java.util.List;

import mx.edu.tecnm.fletes.seguimiento.TipoEventoSeguimiento;

/**
 * Consulta pública por folio (RF-12). Solo expone el avance del flete: no
 * incluye datos del cliente, del operador, costos ni quién recibió.
 */
public record ConsultaPublicaResponse(
        String folio,
        EstadoServicio estado,
        String origen,
        String destino,
        LocalDateTime fechaCarga,
        LocalDateTime fechaEntregaEstimada,
        LocalDateTime fechaEntregaReal,
        List<Evento> historial) {

    public record Evento(TipoEventoSeguimiento evento, LocalDateTime fechaHora, String ubicacion) {
    }
}
