package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OperadorRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(min = 5, max = 20) String licenciaNumero,
        @NotBlank @Pattern(regexp = "^[A-Fa-f]$", message = "debe ser un tipo de licencia federal de la A a la F")
        String licenciaTipo,
        @NotNull LocalDate licenciaVigencia,
        @Pattern(regexp = "^\\d{10}$", message = "debe tener 10 dígitos") String telefono) {
}
