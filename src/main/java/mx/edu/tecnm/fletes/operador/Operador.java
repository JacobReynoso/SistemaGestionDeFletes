package mx.edu.tecnm.fletes.operador;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "operadores")
public class Operador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(name = "licencia_numero", nullable = false, unique = true, length = 20)
    private String licenciaNumero;

    /** Tipo de licencia federal (A a F). */
    @Column(name = "licencia_tipo", nullable = false, length = 1)
    private String licenciaTipo;

    @Column(name = "licencia_vigencia", nullable = false)
    private LocalDate licenciaVigencia;

    @Column(length = 20)
    private String telefono;

    @Column(nullable = false)
    private boolean activo = true;

    protected Operador() {
        // requerido por JPA
    }

    public Operador(String nombre, String licenciaNumero, String licenciaTipo, LocalDate licenciaVigencia,
            String telefono) {
        actualizarDatos(nombre, licenciaNumero, licenciaTipo, licenciaVigencia, telefono);
    }

    public final void actualizarDatos(String nombre, String licenciaNumero, String licenciaTipo,
            LocalDate licenciaVigencia, String telefono) {
        this.nombre = nombre;
        this.licenciaNumero = licenciaNumero;
        this.licenciaTipo = licenciaTipo;
        this.licenciaVigencia = licenciaVigencia;
        this.telefono = telefono;
    }

    /** La licencia es válida hasta el último día de su vigencia, inclusive. */
    public boolean licenciaVigente(LocalDate hoy) {
        return !licenciaVigencia.isBefore(hoy);
    }

    public void desactivar() {
        this.activo = false;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getLicenciaNumero() { return licenciaNumero; }
    public String getLicenciaTipo() { return licenciaTipo; }
    public LocalDate getLicenciaVigencia() { return licenciaVigencia; }
    public String getTelefono() { return telefono; }
    public boolean isActivo() { return activo; }
}
