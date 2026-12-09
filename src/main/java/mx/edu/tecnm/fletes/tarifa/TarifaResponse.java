package mx.edu.tecnm.fletes.tarifa;

import java.math.BigDecimal;
import java.time.LocalDate;

import mx.edu.tecnm.fletes.unidad.TipoUnidad;

public record TarifaResponse(
        Long id,
        Long rutaId,
        String ruta,
        TipoUnidad tipoUnidad,
        BigDecimal precioPorKm,
        BigDecimal precioBase,
        LocalDate vigenteDesde) {

    static TarifaResponse de(Tarifa t) {
        return new TarifaResponse(t.getId(), t.getRuta().getId(),
                t.getRuta().getOrigen() + " - " + t.getRuta().getDestino(), t.getTipoUnidad(), t.getPrecioPorKm(),
                t.getPrecioBase(), t.getVigenteDesde());
    }
}
