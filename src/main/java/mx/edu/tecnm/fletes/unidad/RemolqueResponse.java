package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

public record RemolqueResponse(
        Long id,
        String numEconomico,
        String placas,
        TipoRemolque tipo,
        BigDecimal capacidadKg,
        EstatusUnidad estatus,
        Long unidadId,
        String unidadNumEconomico) {
}
