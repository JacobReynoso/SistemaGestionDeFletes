package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import mx.edu.tecnm.fletes.cliente.Cliente;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;
import mx.edu.tecnm.fletes.operador.Operador;
import mx.edu.tecnm.fletes.unidad.Unidad;

/**
 * Servicio de flete. Los métodos de negocio implementan las transiciones del
 * diagrama de estados (figura 6) y rechazan con 409 cualquier transición inválida.
 */
@Entity
@Table(name = "servicios")
public class ServicioFlete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String folio;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cotizacion_id", nullable = false, unique = true)
    private Cotizacion cotizacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id")
    private Unidad unidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operador_id")
    private Operador operador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoServicio estado = EstadoServicio.CONFIRMADO;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDateTime fechaCarga;

    @Column(name = "fecha_entrega_estimada", nullable = false)
    private LocalDateTime fechaEntregaEstimada;

    @Column(name = "fecha_entrega_real")
    private LocalDateTime fechaEntregaReal;

    @Column(name = "recibido_por", length = 120)
    private String recibidoPor;

    @Column(name = "observaciones_entrega", length = 500)
    private String observacionesEntrega;

    @Column(name = "evidencia_url", length = 500)
    private String evidenciaUrl;

    @Column(name = "motivo_cancelacion", length = 300)
    private String motivoCancelacion;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;

    @Column(name = "costo_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoTotal;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected ServicioFlete() {
        // requerido por JPA
    }

    public ServicioFlete(String folio, Cotizacion cotizacion, LocalDateTime fechaCarga,
            LocalDateTime fechaEntregaEstimada) {
        this.folio = folio;
        this.cotizacion = cotizacion;
        this.cliente = cotizacion.getCliente();
        this.costoTotal = cotizacion.getMonto();
        this.fechaCarga = fechaCarga;
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }

    @PrePersist
    void alCrear() {
        this.creadoEn = LocalDateTime.now();
    }

    /** CU-04: Confirmado → Asignado. Mientras no salga, se puede reasignar. */
    public void asignar(Unidad unidad, Operador operador) {
        exigirEstado("asignar", EstadoServicio.CONFIRMADO, EstadoServicio.ASIGNADO);
        this.unidad = unidad;
        this.operador = operador;
        this.estado = EstadoServicio.ASIGNADO;
    }

    /** El operador inicia el viaje: Asignado → EnTransito. */
    public void iniciarViaje() {
        exigirEstado("iniciar el viaje de", EstadoServicio.ASIGNADO);
        this.estado = EstadoServicio.EN_TRANSITO;
    }

    /** Falla, retraso o imprevisto en ruta: EnTransito → Incidencia. */
    public void registrarIncidencia() {
        exigirEstado("registrar una incidencia en", EstadoServicio.EN_TRANSITO);
        this.estado = EstadoServicio.INCIDENCIA;
    }

    /** Se resuelve y continúa el viaje: Incidencia → EnTransito. */
    public void reanudar() {
        exigirEstado("reanudar", EstadoServicio.INCIDENCIA);
        this.estado = EstadoServicio.EN_TRANSITO;
    }

    /** CU-06: se confirma la entrega con evidencia, EnTransito → Entregado. */
    public void confirmarEntrega(LocalDateTime fecha, String recibidoPor, String observaciones, String evidenciaUrl) {
        exigirEstado("entregar", EstadoServicio.EN_TRANSITO);
        this.fechaEntregaReal = fecha;
        this.recibidoPor = recibidoPor;
        this.observacionesEntrega = observaciones;
        this.evidenciaUrl = evidenciaUrl;
        this.estado = EstadoServicio.ENTREGADO;
    }

    /**
     * RF-13: se cancela antes de la salida (Confirmado o Asignado) o cuando una
     * incidencia impide completar el viaje (figura 6).
     */
    public void cancelar(String motivo, LocalDateTime fecha) {
        exigirEstado("cancelar", EstadoServicio.CONFIRMADO, EstadoServicio.ASIGNADO, EstadoServicio.INCIDENCIA);
        this.motivoCancelacion = motivo;
        this.fechaCancelacion = fecha;
        this.estado = EstadoServicio.CANCELADO;
    }

    /** CU-12: el contador emite la factura, Entregado → Facturado. */
    public void marcarFacturado() {
        exigirEstado("facturar", EstadoServicio.ENTREGADO);
        this.estado = EstadoServicio.FACTURADO;
    }

    private void exigirEstado(String accion, EstadoServicio... permitidos) {
        if (!Set.of(permitidos).contains(estado)) {
            throw new ReglaNegocioException("No se puede " + accion + " el servicio " + folio + " en estado " + estado);
        }
    }

    public Long getId() { return id; }
    public String getFolio() { return folio; }
    public Cotizacion getCotizacion() { return cotizacion; }
    public Cliente getCliente() { return cliente; }
    public Unidad getUnidad() { return unidad; }
    public Operador getOperador() { return operador; }
    public EstadoServicio getEstado() { return estado; }
    public LocalDateTime getFechaCarga() { return fechaCarga; }
    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public LocalDateTime getFechaEntregaReal() { return fechaEntregaReal; }
    public String getRecibidoPor() { return recibidoPor; }
    public String getObservacionesEntrega() { return observacionesEntrega; }
    public String getEvidenciaUrl() { return evidenciaUrl; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public LocalDateTime getFechaCancelacion() { return fechaCancelacion; }
    public BigDecimal getCostoTotal() { return costoTotal; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
