package com.softwareventas.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Valid
    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "id_persona", nullable = false, unique = true)
    @JsonIgnore
    private Persona persona = new Persona();

    @Size(max = 255, message = "Máximo 255 caracteres")
    @Column(name = "direccion", length = 255)
    private String direccion;

    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "distrito", length = 100)
    private String distrito;

    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "provincia", length = 100)
    private String provincia;

    @Size(max = 100, message = "Máximo 100 caracteres")
    @Column(name = "departamento", length = 100)
    private String departamento;

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "cliente", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Direccion> direcciones;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    public Cliente() {}

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Integer getIdPersona() { return persona == null ? null : persona.getIdPersona(); }

    @JsonIgnore
    public Persona getPersona() { return persona; }
    public void setPersona(Persona persona) { this.persona = persona; }

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message = "Los nombres solo admiten letras, espacios, apóstrofos y guiones")
    public String getNombres() { return persona == null ? null : persona.getNombre(); }
    public void setNombres(String nombres) { asegurarPersona().setNombre(nombres); }

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Máximo 100 caracteres")
    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message = "Los apellidos solo admiten letras, espacios, apóstrofos y guiones")
    public String getApellidos() { return persona == null ? null : persona.getApellido(); }
    public void setApellidos(String apellidos) { asegurarPersona().setApellido(apellidos); }

    @NotNull(message = "El tipo de documento es obligatorio")
    public Integer getIdTipoDocumento() { return persona == null ? null : persona.getIdtipoDocumento(); }
    public void setIdTipoDocumento(Integer idTipoDocumento) { asegurarPersona().setIdtipoDocumento(idTipoDocumento); }

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 6, max = 20, message = "Entre 6 y 20 caracteres")
    @Pattern(regexp = "[A-Za-z0-9.-]{6,20}", message = "Usa entre 6 y 20 letras, números, puntos o guiones")
    public String getNumeroDocumento() { return persona == null ? null : persona.getDocumentos(); }
    public void setNumeroDocumento(String numeroDocumento) { asegurarPersona().setDocumentos(numeroDocumento); }

    @Email(message = "Email inválido")
    @Size(max = 150, message = "Máximo 150 caracteres")
    public String getEmail() { return persona == null ? null : persona.getEmail(); }
    public void setEmail(String email) { asegurarPersona().setEmail(email); }

    @Size(max = 15, message = "Máximo 15 dígitos")
    @Pattern(regexp = "^(?:\\s*|[0-9]{7,15})$", message = "Ingresa solo números, entre 7 y 15 dígitos")
    public String getTelefono() { return persona == null ? null : persona.getTelefono(); }
    public void setTelefono(String telefono) { asegurarPersona().setTelefono(telefono); }

    public LocalDateTime getFechaNacimiento() { return persona == null ? null : persona.getFechaNacimiento(); }
    public void setFechaNacimiento(LocalDateTime fechaNacimiento) { asegurarPersona().setFechaNacimiento(fechaNacimiento); }

    @Pattern(regexp = "^[MFO]$", message = "Género inválido (M, F, O)")
    public String getGenero() { return persona == null ? null : persona.getGenero(); }
    public void setGenero(String genero) { asegurarPersona().setGenero(genero); }

    @JsonIgnore
    public TipoDocumento getTipoDocumento() { return persona == null ? null : persona.getTipoDocumento(); }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    @JsonIgnore
    public List<Direccion> getDirecciones() { return direcciones; }
    public void setDirecciones(List<Direccion> direcciones) { this.direcciones = direcciones; }

    public String getNombreCompleto() { return getNombres() + " " + getApellidos(); }

    private Persona asegurarPersona() {
        if (persona == null) persona = new Persona();
        return persona;
    }
}
