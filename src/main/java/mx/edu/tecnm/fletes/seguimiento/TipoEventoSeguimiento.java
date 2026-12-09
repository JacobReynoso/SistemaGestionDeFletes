package mx.edu.tecnm.fletes.seguimiento;

/**
 * Eventos de seguimiento (RF-10: salida, en ruta, llegada, incidencia; RF-14:
 * reanudación). SALIDA inicia el viaje, INCIDENCIA lo detiene y REANUDACION lo
 * retoma. ENTREGA y CANCELACION solo las registra el sistema (RF-11, RF-13).
 */
public enum TipoEventoSeguimiento {
    SALIDA,
    EN_RUTA,
    LLEGADA,
    INCIDENCIA,
    REANUDACION,
    ENTREGA,
    /** Lo registra el sistema al cancelar el servicio (RF-13). */
    CANCELACION
}
