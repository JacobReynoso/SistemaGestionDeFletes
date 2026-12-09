package mx.edu.tecnm.fletes.usuario;

import jakarta.validation.constraints.NotNull;

public record UsuarioUpdateRequest(@NotNull Rol rol, @NotNull Boolean activo, Long clienteId, Long operadorId) {
}
