package mx.edu.tecnm.fletes.mantenimiento;

/**
 * Ciclo de vida: PROGRAMADO → EN_PROCESO → COMPLETADO, o CANCELADO desde
 * cualquiera de los dos primeros. COMPLETADO y CANCELADO son finales.
 */
public enum EstadoMantenimiento {
    PROGRAMADO,
    EN_PROCESO,
    COMPLETADO,
    CANCELADO;

    public boolean esFinal() {
        return this == COMPLETADO || this == CANCELADO;
    }
}
