package mx.edu.tecnm.fletes.security;

import mx.edu.tecnm.fletes.usuario.Rol;

/**
 * Datos del usuario autenticado que necesitan las reglas de negocio
 * (por ejemplo, que un CLIENTE solo vea sus propias cotizaciones).
 */
public record UsuarioActual(Long id, String email, Rol rol, Long clienteId, Long operadorId) {

    public boolean es(Rol otro) {
        return rol == otro;
    }
}
