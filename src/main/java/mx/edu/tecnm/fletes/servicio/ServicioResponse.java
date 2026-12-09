package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.cotizacion.TipoCarga;
import mx.edu.tecnm.fletes.operador.Operador;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;
import mx.edu.tecnm.fletes.unidad.Unidad;

public record ServicioResponse(
        Long id,
        String folio,
        Long cotizacionId,
        String cotizacionFolio,
        Long clienteId,
        String cliente,
        String origen,
        String destino,
        TipoUnidad tipoUnidad,
        TipoCarga tipoCarga,
        BigDecimal pesoKg,
        EstadoServicio estado,
        LocalDateTime fechaCarga,
        LocalDateTime fechaEntregaEstimada,
        LocalDateTime fechaEntregaReal,
        Long unidadId,
        String unidadNumEconomico,
        Long operadorId,
        String operador,
        String recibidoPor,
        String observacionesEntrega,
        String evidenciaUrl,
        String motivoCancelacion,
        BigDecimal costoTotal) {

    public static ServicioResponse de(ServicioFlete s) {
        Cotizacion c = s.getCotizacion();
        Unidad u = s.getUnidad();
        Operador o = s.getOperador();
        return new ServicioResponse(s.getId(), s.getFolio(), c.getId(), c.getFolio(), s.getCliente().getId(),
                s.getCliente().getRazonSocial(), c.getRuta().getOrigen(), c.getRuta().getDestino(), c.getTipoUnidad(),
                c.getTipoCarga(), c.getPesoKg(), s.getEstado(), s.getFechaCarga(), s.getFechaEntregaEstimada(),
                s.getFechaEntregaReal(), u == null ? null : u.getId(), u == null ? null : u.getNumEconomico(),
                o == null ? null : o.getId(), o == null ? null : o.getNombre(), s.getRecibidoPor(),
                s.getObservacionesEntrega(), s.getEvidenciaUrl(), s.getMotivoCancelacion(), s.getCostoTotal());
    }
}
