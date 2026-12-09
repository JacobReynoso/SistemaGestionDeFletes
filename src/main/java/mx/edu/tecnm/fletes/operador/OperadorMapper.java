package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class OperadorMapper {

    private OperadorMapper() {
    }

    public static OperadorResponse toResponse(Operador o, LocalDate hoy) {
        return new OperadorResponse(o.getId(), o.getNombre(), o.getLicenciaNumero(), o.getLicenciaTipo(),
                o.getLicenciaVigencia(), o.licenciaVigente(hoy), ChronoUnit.DAYS.between(hoy, o.getLicenciaVigencia()),
                o.getTelefono(), o.isActivo());
    }

    public static String normalizar(String valor) {
        return valor.trim().toUpperCase();
    }
}
