package mx.edu.tecnm.fletes.servicio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Evidencia de la entrega (RF-11): quién recibe, observaciones y la referencia
 * (URL) de la foto o firma. {@code ubicacion} es opcional; por defecto, el destino.
 */
public record EntregaRequest(
        @NotBlank @Size(max = 120) String recibidoPor,
        @Size(max = 500) String observaciones,
        @Size(max = 500) @Pattern(regexp = "^https?://\\S+$", message = "debe ser una URL http o https")
        String evidenciaUrl,
        @Size(max = 150) String ubicacion) {
}
