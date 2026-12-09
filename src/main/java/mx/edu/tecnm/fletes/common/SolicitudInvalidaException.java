package mx.edu.tecnm.fletes.common;

/**
 * Los datos de la solicitud son incoherentes entre sí (HTTP 400).
 */
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
