package mx.edu.tecnm.fletes.seguimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SeguimientoResponse(
        Long id,
        LocalDateTime fechaHora,
        TipoEventoSeguimiento evento,
        String ubicacion,
        BigDecimal latitud,
        BigDecimal longitud,
        String descripcion,
        String registradoPor) {

    public static SeguimientoResponse de(Seguimiento s) {
        return new SeguimientoResponse(s.getId(), s.getFechaHora(), s.getEvento(), s.getUbicacion(), s.getLatitud(),
                s.getLongitud(), s.getDescripcion(), s.getRegistradoPor());
    }
}
