package mx.edu.tecnm.fletes.seguimiento;

/**
 * Eventos de seguimiento (RF-10: salida, en ruta, llegada, incidencia; RF-14:
 * reanudación). SALIDA inicia el viaje, INCIDENCIA lo detiene y REANUDACION lo
 * retoma. ENTREGA solo la registra el sistema al confirmar la entrega (RF-11).
 */
public enum TipoEventoSeguimiento {
    SALIDA,
    EN_RUTA,
    LLEGADA,
    INCIDENCIA,
    REANUDACION,
    ENTREGA
}
