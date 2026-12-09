package mx.edu.tecnm.fletes.reporte;

import java.math.BigDecimal;

/**
 * Facturación de un cliente en el periodo: lo facturado (subtotal, IVA, total),
 * lo cobrado (facturas pagadas) y lo pendiente de cobro.
 */
public record IngresoClienteResponse(
        Long clienteId,
        String cliente,
        String rfc,
        long facturas,
        BigDecimal subtotal,
        BigDecimal iva,
        BigDecimal total,
        BigDecimal cobrado,
        BigDecimal pendiente) {
}
