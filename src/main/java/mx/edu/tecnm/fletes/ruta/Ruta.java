package mx.edu.tecnm.fletes.ruta;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rutas")
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String origen;

    @Column(nullable = false, length = 120)
    private String destino;

    @Column(name = "distancia_km", nullable = false, precision = 8, scale = 2)
    private BigDecimal distanciaKm;

    @Column(name = "tiempo_estimado_horas", nullable = false, precision = 5, scale = 2)
    private BigDecimal tiempoEstimadoHoras;

    @Column(nullable = false)
    private boolean activo = true;

    protected Ruta() {
        // requerido por JPA
    }

    public Ruta(String origen, String destino, BigDecimal distanciaKm, BigDecimal tiempoEstimadoHoras) {
        actualizarDatos(origen, destino, distanciaKm, tiempoEstimadoHoras);
    }

    public final void actualizarDatos(String origen, String destino, BigDecimal distanciaKm,
            BigDecimal tiempoEstimadoHoras) {
        this.origen = origen;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
        this.tiempoEstimadoHoras = tiempoEstimadoHoras;
    }

    public void desactivar() {
        this.activo = false;
    }

    public Long getId() { return id; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public BigDecimal getDistanciaKm() { return distanciaKm; }
    public BigDecimal getTiempoEstimadoHoras() { return tiempoEstimadoHoras; }
    public boolean isActivo() { return activo; }
}
