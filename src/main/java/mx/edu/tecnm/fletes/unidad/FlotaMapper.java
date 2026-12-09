package mx.edu.tecnm.fletes.unidad;

public final class FlotaMapper {

    private FlotaMapper() {
    }

    public static UnidadResponse toResponse(Unidad u) {
        return new UnidadResponse(u.getId(), u.getNumEconomico(), u.getPlacas(), u.getMarca(), u.getModelo(),
                u.getAnio(), u.getTipo(), u.getCapacidadKg(), u.getEstatus());
    }

    public static RemolqueResponse toResponse(Remolque r) {
        Unidad unidad = r.getUnidad();
        return new RemolqueResponse(r.getId(), r.getNumEconomico(), r.getPlacas(), r.getTipo(), r.getCapacidadKg(),
                r.getEstatus(), unidad == null ? null : unidad.getId(),
                unidad == null ? null : unidad.getNumEconomico());
    }

    /** Números económicos y placas se guardan sin espacios y en mayúsculas. */
    public static String normalizar(String valor) {
        return valor.trim().toUpperCase();
    }
}
