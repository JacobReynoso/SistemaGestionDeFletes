package mx.edu.tecnm.fletes.common;

/**
 * La operación viola una regla de negocio o de integridad (HTTP 409).
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
