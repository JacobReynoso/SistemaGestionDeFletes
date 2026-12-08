package mx.edu.tecnm.fletes.cliente;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteResponse toResponse(Cliente c) {
        return new ClienteResponse(c.getId(), c.getRazonSocial(), c.getRfc(), c.getContacto(), c.getTelefono(),
                c.getEmail(), c.getTipo(), c.isActivo());
    }

    public static Cliente toEntity(ClienteRequest req) {
        return new Cliente(req.razonSocial().trim(), normalizarRfc(req.rfc()), req.contacto(), req.telefono(),
                req.email(), req.tipo());
    }

    public static void actualizar(Cliente cliente, ClienteRequest req) {
        cliente.actualizarDatos(req.razonSocial().trim(), normalizarRfc(req.rfc()), req.contacto(), req.telefono(),
                req.email(), req.tipo());
    }

    public static String normalizarRfc(String rfc) {
        return rfc.trim().toUpperCase();
    }
}
