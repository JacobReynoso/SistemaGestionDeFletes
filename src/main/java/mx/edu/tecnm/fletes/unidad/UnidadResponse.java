package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

public record UnidadResponse(
        Long id,
        String numEconomico,
        String placas,
        String marca,
        String modelo,
        Integer anio,
        TipoUnidad tipo,
        BigDecimal capacidadKg,
        EstatusUnidad estatus) {
}
