package mx.edu.tecnm.fletes.mantenimiento;

import java.math.BigDecimal;
import java.time.LocalDate;

import mx.edu.tecnm.fletes.unidad.EstatusUnidad;

public record MantenimientoResponse(
        Long id,
        Long unidadId,
        String unidadNumEconomico,
        EstatusUnidad unidadEstatus,
        TipoMantenimiento tipo,
        String descripcion,
        LocalDate fechaProgramada,
        Integer kilometraje,
        BigDecimal costo,
        EstadoMantenimiento estado) {

    static MantenimientoResponse de(Mantenimiento m) {
        return new MantenimientoResponse(m.getId(), m.getUnidad().getId(), m.getUnidad().getNumEconomico(),
                m.getUnidad().getEstatus(), m.getTipo(), m.getDescripcion(), m.getFechaProgramada(),
                m.getKilometraje(), m.getCosto(), m.getEstado());
    }
}
