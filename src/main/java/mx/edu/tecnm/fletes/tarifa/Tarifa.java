package mx.edu.tecnm.fletes.tarifa;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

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
import mx.edu.tecnm.fletes.ruta.Ruta;
import mx.edu.tecnm.fletes.unidad.TipoUnidad;

/**
 * Precio de una ruta para un tipo de unidad a partir de una fecha. La tarifa
 * vigente en una fecha es la de {@code vigenteDesde} más reciente que no la supere.
 */
@Entity
@Table(name = "tarifas")
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ruta_id", nullable = false)
    private Ruta ruta;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_unidad", nullable = false, length = 20)
    private TipoUnidad tipoUnidad;

    @Column(name = "precio_por_km", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioPorKm;

    @Column(name = "precio_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioBase;

    @Column(name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    protected Tarifa() {
        // requerido por JPA
    }

    public Tarifa(Ruta ruta, TipoUnidad tipoUnidad, BigDecimal precioPorKm, BigDecimal precioBase,
            LocalDate vigenteDesde) {
        actualizarDatos(ruta, tipoUnidad, precioPorKm, precioBase, vigenteDesde);
    }

    public final void actualizarDatos(Ruta ruta, TipoUnidad tipoUnidad, BigDecimal precioPorKm, BigDecimal precioBase,
            LocalDate vigenteDesde) {
        this.ruta = ruta;
        this.tipoUnidad = tipoUnidad;
        this.precioPorKm = precioPorKm;
        this.precioBase = precioBase;
        this.vigenteDesde = vigenteDesde;
    }

    /** Monto del flete con esta tarifa (RF-06): precio base + precio por km × distancia. */
    public BigDecimal calcular(BigDecimal distanciaKm) {
        return precioBase.add(precioPorKm.multiply(distanciaKm)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() { return id; }
    public Ruta getRuta() { return ruta; }
    public TipoUnidad getTipoUnidad() { return tipoUnidad; }
    public BigDecimal getPrecioPorKm() { return precioPorKm; }
    public BigDecimal getPrecioBase() { return precioBase; }
    public LocalDate getVigenteDesde() { return vigenteDesde; }
}
