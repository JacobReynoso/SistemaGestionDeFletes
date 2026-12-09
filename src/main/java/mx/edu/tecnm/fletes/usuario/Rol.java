package mx.edu.tecnm.fletes.usuario;

/**
 * Roles del sistema (RF-02). CLIENTE y OPERADOR se vinculan con su registro de cliente u operador.
 */
public enum Rol {
    ADMIN,
    DISPATCHER,
    CLIENTE,
    CONTADOR,
    /** Chofer: registra el seguimiento de los servicios que tiene asignados. */
    OPERADOR
}
