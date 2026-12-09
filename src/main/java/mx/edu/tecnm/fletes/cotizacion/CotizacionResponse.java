package mx.edu.tecnm.fletes.cotizacion;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import mx.edu.tecnm.fletes.unidad.TipoUnidad;

public record CotizacionResponse(
        Long id,
        String folio,
        Long clienteId,
        String cliente,
        Long rutaId,
        String origen,
        String destino,
        BigDecimal distanciaKm,
        TipoUnidad tipoUnidad,
        TipoCarga tipoCarga,
        BigDecimal pesoKg,
        BigDecimal precioBase,
        BigDecimal precioPorKm,
        BigDecimal monto,
        EstadoCotizacion estado,
        LocalDateTime fecha) {

    static CotizacionResponse de(Cotizacion c) {
        return new CotizacionResponse(c.getId(), c.getFolio(), c.getCliente().getId(), c.getCliente().getRazonSocial(),
                c.getRuta().getId(), c.getRuta().getOrigen(), c.getRuta().getDestino(), c.getDistanciaKm(),
                c.getTipoUnidad(), c.getTipoCarga(), c.getPesoKg(), c.getPrecioBase(), c.getPrecioPorKm(),
                c.getMonto(), c.getEstado(), c.getFecha());
    }
}
