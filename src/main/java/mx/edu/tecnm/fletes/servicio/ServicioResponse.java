package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.cotizacion.TipoCarga;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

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
        BigDecimal costoTotal) {

    static ServicioResponse de(ServicioFlete s) {
        Cotizacion c = s.getCotizacion();
        return new ServicioResponse(s.getId(), s.getFolio(), c.getId(), c.getFolio(), s.getCliente().getId(),
                s.getCliente().getRazonSocial(), c.getRuta().getOrigen(), c.getRuta().getDestino(), c.getTipoUnidad(),
                c.getTipoCarga(), c.getPesoKg(), s.getEstado(), s.getFechaCarga(), s.getFechaEntregaEstimada(),
                s.getCostoTotal());
    }
}
