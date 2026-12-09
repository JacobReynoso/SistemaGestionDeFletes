package mx.edu.tecnm.fletes.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code clienteId} es obligatorio para el rol CLIENTE y {@code operadorId}
 * para el rol OPERADOR; los demás roles no llevan ninguno.
 */
public record RegistroRequest(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres") String password,
        @NotNull Rol rol,
        Long clienteId,
        Long operadorId) {
}
