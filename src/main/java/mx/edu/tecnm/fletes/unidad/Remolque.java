package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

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

@Entity
@Table(name = "remolques")
public class Remolque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "num_economico", nullable = false, unique = true, length = 20)
    private String numEconomico;

    @Column(nullable = false, length = 10)
    private String placas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoRemolque tipo;

    @Column(name = "capacidad_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal capacidadKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstatusUnidad estatus = EstatusUnidad.DISPONIBLE;

    /** Unidad (tractocamión) que arrastra el remolque; nulo si está libre. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unidad_id", unique = true)
    private Unidad unidad;

    protected Remolque() {
        // requerido por JPA
    }

    public Remolque(String numEconomico, String placas, TipoRemolque tipo, BigDecimal capacidadKg) {
        actualizarDatos(numEconomico, placas, tipo, capacidadKg);
    }

    public final void actualizarDatos(String numEconomico, String placas, TipoRemolque tipo, BigDecimal capacidadKg) {
        this.numEconomico = numEconomico;
        this.placas = placas;
        this.tipo = tipo;
        this.capacidadKg = capacidadKg;
    }

    public void asignarA(Unidad unidad) {
        this.unidad = unidad;
    }

    public void cambiarEstatus(EstatusUnidad nuevo) {
        this.estatus = nuevo;
    }

    public void darDeBaja() {
        this.estatus = EstatusUnidad.BAJA;
        this.unidad = null;
    }

    public Long getId() { return id; }
    public String getNumEconomico() { return numEconomico; }
    public String getPlacas() { return placas; }
    public TipoRemolque getTipo() { return tipo; }
    public BigDecimal getCapacidadKg() { return capacidadKg; }
    public EstatusUnidad getEstatus() { return estatus; }
    public Unidad getUnidad() { return unidad; }
}
