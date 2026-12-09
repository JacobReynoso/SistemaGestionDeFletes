package mx.edu.tecnm.fletes.usuario;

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
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol;

    @Column(nullable = false)
    private boolean activo = true;

    /** Cliente al que representa un usuario con rol CLIENTE. */
    @Column(name = "cliente_id")
    private Long clienteId;

    /** Operador (chofer) que corresponde a un usuario con rol OPERADOR. */
    @Column(name = "operador_id")
    private Long operadorId;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    protected Usuario() {
        // requerido por JPA
    }

    public Usuario(String email, String passwordHash, Rol rol) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }

    public Usuario(String email, String passwordHash, Rol rol, Long clienteId, Long operadorId) {
        this(email, passwordHash, rol);
        this.clienteId = clienteId;
        this.operadorId = operadorId;
    }

    @PrePersist
    void alCrear() {
        this.creadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Rol getRol() { return rol; }
    public boolean isActivo() { return activo; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
    public Long getClienteId() { return clienteId; }
    public Long getOperadorId() { return operadorId; }

    public void cambiarRol(Rol rol, Long clienteId, Long operadorId) {
        this.rol = rol;
        this.clienteId = clienteId;
        this.operadorId = operadorId;
    }
    public void setActivo(boolean activo) { this.activo = activo; }
}
