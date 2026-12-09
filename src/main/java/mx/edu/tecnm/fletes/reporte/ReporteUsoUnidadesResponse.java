package mx.edu.tecnm.fletes.reporte;

import java.time.LocalDate;
import java.util.List;

/** Unidades ordenadas de la más a la menos usada. */
public record ReporteUsoUnidadesResponse(LocalDate desde, LocalDate hasta, List<UsoUnidadResponse> unidades) {
}
