package mx.edu.tecnm.fletes.security;

import mx.edu.tecnm.fletes.usuario.Rol;

public record LoginResponse(String token, String tipo, long expiraEnSegundos, String email, Rol rol) {
}
