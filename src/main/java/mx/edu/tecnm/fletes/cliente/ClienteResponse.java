package mx.edu.tecnm.fletes.cliente;

public record ClienteResponse(
        Long id,
        String razonSocial,
        String rfc,
        String contacto,
        String telefono,
        String email,
        TipoCliente tipo,
        boolean activo) {
}
