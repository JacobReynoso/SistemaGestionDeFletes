package mx.edu.tecnm.fletes.seguimiento;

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
import mx.edu.tecnm.fletes.servicio.ServicioFlete;

/**
 * Evento de la bitácora de un servicio: fecha y hora, ubicación, coordenadas
 * opcionales y descripción (obligatoria en las incidencias).
 */
@Entity
@Table(name = "seguimientos")
public class Seguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false)
    private ServicioFlete servicio;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoEventoSeguimiento evento;

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Column(precision = 9, scale = 6)
    private BigDecimal latitud;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitud;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "registrado_por", nullable = false, length = 120)
    private String registradoPor;

    protected Seguimiento() {
        // requerido por JPA
    }

    public Seguimiento(ServicioFlete servicio, LocalDateTime fechaHora, TipoEventoSeguimiento evento,
            String ubicacion, BigDecimal latitud, BigDecimal longitud, String descripcion, String registradoPor) {
        this.servicio = servicio;
        this.fechaHora = fechaHora;
        this.evento = evento;
        this.ubicacion = ubicacion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.descripcion = descripcion;
        this.registradoPor = registradoPor;
    }

    public Long getId() { return id; }
    public ServicioFlete getServicio() { return servicio; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public TipoEventoSeguimiento getEvento() { return evento; }
    public String getUbicacion() { return ubicacion; }
    public BigDecimal getLatitud() { return latitud; }
    public BigDecimal getLongitud() { return longitud; }
    public String getDescripcion() { return descripcion; }
    public String getRegistradoPor() { return registradoPor; }
}
