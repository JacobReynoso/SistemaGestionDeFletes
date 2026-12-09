package mx.edu.tecnm.fletes.usuario;

public final class UsuarioMapper {

    private UsuarioMapper() {
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getEmail(), u.getRol(), u.isActivo(), u.getClienteId(),
                u.getOperadorId(), u.getCreadoEn());
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }
}
