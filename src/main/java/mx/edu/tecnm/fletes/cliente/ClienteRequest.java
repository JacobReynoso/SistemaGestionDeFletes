package mx.edu.tecnm.fletes.cliente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank @Size(max = 150) String razonSocial,
        @NotBlank
        @Pattern(regexp = "^[A-ZÑ&]{3,4}\\d{6}[A-Z0-9]{3}$", flags = Pattern.Flag.CASE_INSENSITIVE,
                message = "no tiene un formato de RFC válido (12 caracteres para persona moral, 13 para física)")
        String rfc,
        @Size(max = 120) String contacto,
        @Pattern(regexp = "^\\d{10}$", message = "debe tener 10 dígitos") String telefono,
        @Email @Size(max = 120) String email,
        @NotNull TipoCliente tipo) {
}
