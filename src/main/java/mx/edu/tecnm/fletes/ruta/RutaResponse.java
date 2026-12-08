package mx.edu.tecnm.fletes.ruta;

import java.math.BigDecimal;

public record RutaResponse(
        Long id,
        String origen,
        String destino,
        BigDecimal distanciaKm,
        BigDecimal tiempoEstimadoHoras,
        boolean activo) {

    static RutaResponse de(Ruta r) {
        return new RutaResponse(r.getId(), r.getOrigen(), r.getDestino(), r.getDistanciaKm(),
                r.getTiempoEstimadoHoras(), r.isActivo());
    }
}
