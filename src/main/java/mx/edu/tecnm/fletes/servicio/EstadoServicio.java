package mx.edu.tecnm.fletes.servicio;

/**
 * Estados del servicio de flete según el diagrama de estados (figura 6). El
 * estado "Cotizado" vive en la cotización; el servicio nace CONFIRMADO.
 */
public enum EstadoServicio {
    CONFIRMADO,
    ASIGNADO,
    EN_TRANSITO,
    INCIDENCIA,
    ENTREGADO,
    FACTURADO,
    CANCELADO
}
