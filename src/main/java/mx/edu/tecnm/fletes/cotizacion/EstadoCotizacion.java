package mx.edu.tecnm.fletes.cotizacion;

/**
 * PENDIENTE corresponde al estado "Cotizado" del ciclo de vida del flete (figura 6);
 * al confirmarse se convierte en un servicio y la cotización queda CONFIRMADA.
 */
public enum EstadoCotizacion {
    PENDIENTE,
    CONFIRMADA,
    CANCELADA
}
