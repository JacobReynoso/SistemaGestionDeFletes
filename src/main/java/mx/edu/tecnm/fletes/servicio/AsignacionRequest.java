package mx.edu.tecnm.fletes.servicio;

import jakarta.validation.constraints.NotNull;

public record AsignacionRequest(@NotNull Long unidadId, @NotNull Long operadorId) {
}
