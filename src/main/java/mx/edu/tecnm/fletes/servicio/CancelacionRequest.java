package mx.edu.tecnm.fletes.servicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelacionRequest(@NotBlank @Size(max = 300) String motivo) {
}
