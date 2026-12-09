package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;

/**
 * {@code diasParaVencer} es negativo cuando la licencia ya venció.
 */
public record OperadorResponse(
        Long id,
        String nombre,
        String licenciaNumero,
        String licenciaTipo,
        LocalDate licenciaVigencia,
        boolean licenciaVigente,
        long diasParaVencer,
        String telefono,
        boolean activo) {
}
