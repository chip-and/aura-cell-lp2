package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @NotBlank
    @Size(max = 50)
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Size(max = 255)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", nullable = false)
    private String password;

    @Email
    @Size(max = 100)
    @Column(name = "email", unique = true, length = 100)
    private String email;

    @Size(max = 120)
    @Column(name = "nombre_completo", length = 120)
    private String nombreCompleto;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_persona", unique = true)
    private Persona persona;

    @Size(max = 500)
    @Column(name = "foto_perfil", length = 500)
    private String fotoPerfil;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private Rol rol = Rol.VENDEDOR;

    @Column(name = "activo")
    private Boolean activo = true;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_telefono", length = 20)
    private String whatsappTelefono;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_notificaciones_habilitadas", nullable = false)
    private Boolean whatsappNotificacionesHabilitadas = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_consentimiento_fecha")
    private java.time.LocalDateTime whatsappConsentimientoFecha;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_desactivado_fecha")
    private java.time.LocalDateTime whatsappDesactivadoFecha;

    @Column(name = "fecha_creacion", updatable = false)
    private java.time.LocalDateTime fechaCreacion = java.time.LocalDateTime.now();

    public enum Rol {
        ADMIN, VENDEDOR, ALMACEN, TECNICO
    }

    public Usuario() {}

    // UserDetails implementation
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() { return password; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return Boolean.TRUE.equals(activo); }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return Boolean.TRUE.equals(activo); }

    // Getters and Setters
    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona persona) { this.persona = persona; }
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public String getWhatsappTelefono() { return whatsappTelefono; }
    public void setWhatsappTelefono(String whatsappTelefono) { this.whatsappTelefono = whatsappTelefono; }
    public Boolean getWhatsappNotificacionesHabilitadas() { return whatsappNotificacionesHabilitadas; }
    public void setWhatsappNotificacionesHabilitadas(Boolean habilitadas) { this.whatsappNotificacionesHabilitadas = habilitadas; }
    public java.time.LocalDateTime getWhatsappConsentimientoFecha() { return whatsappConsentimientoFecha; }
    public void setWhatsappConsentimientoFecha(java.time.LocalDateTime fecha) { this.whatsappConsentimientoFecha = fecha; }
    public java.time.LocalDateTime getWhatsappDesactivadoFecha() { return whatsappDesactivadoFecha; }
    public void setWhatsappDesactivadoFecha(java.time.LocalDateTime fecha) { this.whatsappDesactivadoFecha = fecha; }
    public java.time.LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(java.time.LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
