package mx.edu.tecnm.fletes.usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(Long id, String email, Rol rol, boolean activo, Long clienteId, Long operadorId,
        LocalDateTime creadoEn) {
}
