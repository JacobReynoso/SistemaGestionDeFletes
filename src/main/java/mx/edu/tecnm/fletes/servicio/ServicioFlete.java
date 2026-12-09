package mx.edu.tecnm.fletes.servicio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import mx.edu.tecnm.fletes.cotizacion.Cotizacion;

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoServicio estado = EstadoServicio.CONFIRMADO;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDateTime fechaCarga;

    @Column(name = "fecha_entrega_estimada", nullable = false)
    private LocalDateTime fechaEntregaEstimada;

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

    public Long getId() { return id; }
    public String getFolio() { return folio; }
    public Cotizacion getCotizacion() { return cotizacion; }
    public Cliente getCliente() { return cliente; }
    public EstadoServicio getEstado() { return estado; }
    public LocalDateTime getFechaCarga() { return fechaCarga; }
    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public BigDecimal getCostoTotal() { return costoTotal; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
