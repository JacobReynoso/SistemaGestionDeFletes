package mx.edu.tecnm.fletes.reporte;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReporteIngresosResponse(
        LocalDate desde,
        LocalDate hasta,
        List<IngresoClienteResponse> clientes,
        BigDecimal totalFacturado,
        BigDecimal totalCobrado,
        BigDecimal totalPendiente) {
}
