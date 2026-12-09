package mx.edu.tecnm.fletes.factura;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FacturaResponse(
        Long id,
        String folioFiscal,
        Long servicioId,
        String servicioFolio,
        Long clienteId,
        String cliente,
        String rfcCliente,
        LocalDateTime fecha,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        EstadoFactura estado,
        FormaPago formaPago,
        LocalDateTime fechaPago,
        String referenciaPago) {

    static FacturaResponse de(Factura f) {
        var s = f.getServicio();
        return new FacturaResponse(f.getId(), f.getFolioFiscal(), s.getId(), s.getFolio(), s.getCliente().getId(),
                s.getCliente().getRazonSocial(), s.getCliente().getRfc(), f.getFecha(), f.getSubtotal(), f.getIva(),
                f.getTotal(), f.getEstado(), f.getFormaPago(), f.getFechaPago(), f.getReferenciaPago());
    }
}
