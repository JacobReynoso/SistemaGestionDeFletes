package mx.edu.tecnm.fletes.factura;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.servicio.ServicioFlete;

/**
 * Factura de un servicio entregado (RF-22) con el registro de su pago (RF-23).
 */
@Entity
@Table(name = "facturas")
public class Factura {

    /** Tasa general del IVA en México. */
    static final BigDecimal TASA_IVA = new BigDecimal("0.16");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "folio_fiscal", nullable = false, unique = true, length = 36)
    private String folioFiscal;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false, unique = true)
    private ServicioFlete servicio;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal iva;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoFactura estado = EstadoFactura.PENDIENTE;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pago", length = 20)
    private FormaPago formaPago;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "referencia_pago", length = 100)
    private String referenciaPago;

    protected Factura() {
        // requerido por JPA
    }

    /** Subtotal = costo del servicio; IVA = 16 % redondeado a centavos; total = subtotal + IVA. */
    public Factura(String folioFiscal, ServicioFlete servicio, LocalDateTime fecha) {
        this.folioFiscal = folioFiscal;
        this.servicio = servicio;
        this.fecha = fecha;
        this.subtotal = servicio.getCostoTotal().setScale(2, RoundingMode.HALF_UP);
        this.iva = subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        this.total = subtotal.add(iva);
    }

    /** Registra el pago por el total; una factura se paga una sola vez. */
    public void registrarPago(FormaPago forma, LocalDateTime fechaPago, String referencia) {
        if (estado == EstadoFactura.PAGADA) {
            throw new ReglaNegocioException("La factura " + folioFiscal + " ya está pagada");
        }
        this.formaPago = forma;
        this.fechaPago = fechaPago;
        this.referenciaPago = referencia;
        this.estado = EstadoFactura.PAGADA;
    }

    public Long getId() { return id; }
    public String getFolioFiscal() { return folioFiscal; }
    public ServicioFlete getServicio() { return servicio; }
    public LocalDateTime getFecha() { return fecha; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getIva() { return iva; }
    public BigDecimal getTotal() { return total; }
    public EstadoFactura getEstado() { return estado; }
    public FormaPago getFormaPago() { return formaPago; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public String getReferenciaPago() { return referenciaPago; }
}
