package mx.edu.tecnm.fletes.cliente;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @Column(nullable = false, unique = true, length = 13)
    private String rfc;

    @Column(length = 120)
    private String contacto;

    @Column(length = 20)
    private String telefono;

    @Column(length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCliente tipo;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected Cliente() {
        // requerido por JPA
    }

    public Cliente(String razonSocial, String rfc, String contacto, String telefono, String email, TipoCliente tipo) {
        actualizarDatos(razonSocial, rfc, contacto, telefono, email, tipo);
    }

    @PrePersist
    void alCrear() {
        this.creadoEn = LocalDateTime.now();
    }

    public final void actualizarDatos(String razonSocial, String rfc, String contacto, String telefono,
            String email, TipoCliente tipo) {
        this.razonSocial = razonSocial;
        this.rfc = rfc;
        this.contacto = contacto;
        this.telefono = telefono;
        this.email = email;
        this.tipo = tipo;
    }

    public void desactivar() {
        this.activo = false;
    }

    public Long getId() { return id; }
    public String getRazonSocial() { return razonSocial; }
    public String getRfc() { return rfc; }
    public String getContacto() { return contacto; }
    public String getTelefono() { return telefono; }
    public String getEmail() { return email; }
    public TipoCliente getTipo() { return tipo; }
    public boolean isActivo() { return activo; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
