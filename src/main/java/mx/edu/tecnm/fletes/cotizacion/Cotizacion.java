package mx.edu.tecnm.fletes.cotizacion;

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
import jakarta.persistence.Table;
import mx.edu.tecnm.fletes.cliente.Cliente;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.tarifa.Tarifa;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

@Entity
@Table(name = "cotizaciones")
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String folio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ruta_id", nullable = false)
    private Ruta ruta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_unidad", nullable = false, length = 20)
    private TipoUnidad tipoUnidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_carga", nullable = false, length = 30)
    private TipoCarga tipoCarga;

    @Column(name = "peso_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "distancia_km", nullable = false, precision = 8, scale = 2)
    private BigDecimal distanciaKm;

    @Column(name = "precio_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioBase;

    @Column(name = "precio_por_km", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPorKm;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCotizacion estado = EstadoCotizacion.PENDIENTE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    protected Cotizacion() {
        // requerido por JPA
    }

    /**
     * Calcula el monto con la tarifa vigente y copia sus precios para que el
     * historial no cambie si la tarifa se modifica después.
     */
    public Cotizacion(String folio, Cliente cliente, Ruta ruta, Tarifa tarifa, TipoCarga tipoCarga,
            BigDecimal pesoKg, LocalDateTime fecha) {
        this.folio = folio;
        this.cliente = cliente;
        this.ruta = ruta;
        this.tipoUnidad = tarifa.getTipoUnidad();
        this.tipoCarga = tipoCarga;
        this.pesoKg = pesoKg;
        this.distanciaKm = ruta.getDistanciaKm();
        this.precioBase = tarifa.getPrecioBase();
        this.precioPorKm = tarifa.getPrecioPorKm();
        this.monto = tarifa.calcular(ruta.getDistanciaKm());
        this.fecha = fecha;
    }

    public void confirmar() {
        validarPendiente("confirmar");
        this.estado = EstadoCotizacion.CONFIRMADA;
    }

    public void cancelar() {
        validarPendiente("cancelar");
        this.estado = EstadoCotizacion.CANCELADA;
    }

    private void validarPendiente(String accion) {
        if (estado != EstadoCotizacion.PENDIENTE) {
            throw new ReglaNegocioException("No se puede " + accion + " la cotización " + folio + " porque está " + estado);
        }
    }

    public Long getId() { return id; }
    public String getFolio() { return folio; }
    public Cliente getCliente() { return cliente; }
    public Ruta getRuta() { return ruta; }
    public TipoUnidad getTipoUnidad() { return tipoUnidad; }
    public TipoCarga getTipoCarga() { return tipoCarga; }
    public BigDecimal getPesoKg() { return pesoKg; }
    public BigDecimal getDistanciaKm() { return distanciaKm; }
    public BigDecimal getPrecioBase() { return precioBase; }
    public BigDecimal getPrecioPorKm() { return precioPorKm; }
    public BigDecimal getMonto() { return monto; }
    public EstadoCotizacion getEstado() { return estado; }
    public LocalDateTime getFecha() { return fecha; }
}
