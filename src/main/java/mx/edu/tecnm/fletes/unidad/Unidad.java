package mx.edu.tecnm.fletes.unidad;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "unidades")
public class Unidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "num_economico", nullable = false, unique = true, length = 20)
    private String numEconomico;

    @Column(nullable = false, unique = true, length = 10)
    private String placas;

    @Column(nullable = false, length = 60)
    private String marca;

    @Column(nullable = false, length = 60)
    private String modelo;

    @Column(nullable = false)
    private Integer anio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoUnidad tipo;

    @Column(name = "capacidad_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal capacidadKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstatusUnidad estatus = EstatusUnidad.DISPONIBLE;

    protected Unidad() {
        // requerido por JPA
    }

    public Unidad(String numEconomico, String placas, String marca, String modelo, Integer anio, TipoUnidad tipo,
            BigDecimal capacidadKg) {
        actualizarDatos(numEconomico, placas, marca, modelo, anio, tipo, capacidadKg);
    }

    public final void actualizarDatos(String numEconomico, String placas, String marca, String modelo, Integer anio,
            TipoUnidad tipo, BigDecimal capacidadKg) {
        this.numEconomico = numEconomico;
        this.placas = placas;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.tipo = tipo;
        this.capacidadKg = capacidadKg;
    }

    public boolean esDeBaja() {
        return estatus == EstatusUnidad.BAJA;
    }

    public void cambiarEstatus(EstatusUnidad nuevo) {
        this.estatus = nuevo;
    }

    public Long getId() { return id; }
    public String getNumEconomico() { return numEconomico; }
    public String getPlacas() { return placas; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public Integer getAnio() { return anio; }
    public TipoUnidad getTipo() { return tipo; }
    public BigDecimal getCapacidadKg() { return capacidadKg; }
    public EstatusUnidad getEstatus() { return estatus; }
}
