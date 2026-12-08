package mx.edu.tecnm.fletes.mantenimiento;

import java.math.BigDecimal;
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
import mx.edu.tecnm.fletes.common.ReglaNegocioException;
import mx.edu.tecnm.fletes.unidad.Unidad;

@Entity
@Table(name = "mantenimientos")
public class Mantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unidad_id", nullable = false)
    private Unidad unidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMantenimiento tipo;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Column(name = "fecha_programada", nullable = false)
    private LocalDate fechaProgramada;

    private Integer kilometraje;

    @Column(precision = 10, scale = 2)
    private BigDecimal costo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoMantenimiento estado = EstadoMantenimiento.PROGRAMADO;

    protected Mantenimiento() {
        // requerido por JPA
    }

    public Mantenimiento(Unidad unidad, TipoMantenimiento tipo, String descripcion, LocalDate fechaProgramada,
            Integer kilometraje, BigDecimal costo) {
        this.unidad = unidad;
        reprogramar(tipo, descripcion, fechaProgramada, kilometraje, costo);
    }

    /** Solo un mantenimiento PROGRAMADO puede modificarse. */
    public void reprogramar(TipoMantenimiento tipo, String descripcion, LocalDate fechaProgramada,
            Integer kilometraje, BigDecimal costo) {
        if (estado != EstadoMantenimiento.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede modificar un mantenimiento PROGRAMADO; estado actual: " + estado);
        }
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaProgramada = fechaProgramada;
        this.kilometraje = kilometraje;
        this.costo = costo;
    }

    public void iniciar() {
        if (estado != EstadoMantenimiento.PROGRAMADO) {
            throw new ReglaNegocioException("Solo se puede iniciar un mantenimiento PROGRAMADO; estado actual: " + estado);
        }
        this.estado = EstadoMantenimiento.EN_PROCESO;
    }

    public void completar(Integer kilometraje, BigDecimal costo) {
        validarNoFinal("completar");
        this.kilometraje = kilometraje;
        this.costo = costo;
        this.estado = EstadoMantenimiento.COMPLETADO;
    }

    public void cancelar() {
        validarNoFinal("cancelar");
        this.estado = EstadoMantenimiento.CANCELADO;
    }

    private void validarNoFinal(String accion) {
        if (estado.esFinal()) {
            throw new ReglaNegocioException("No se puede " + accion + " un mantenimiento " + estado);
        }
    }

    public Long getId() { return id; }
    public Unidad getUnidad() { return unidad; }
    public TipoMantenimiento getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public LocalDate getFechaProgramada() { return fechaProgramada; }
    public Integer getKilometraje() { return kilometraje; }
    public BigDecimal getCosto() { return costo; }
    public EstadoMantenimiento getEstado() { return estado; }
}
