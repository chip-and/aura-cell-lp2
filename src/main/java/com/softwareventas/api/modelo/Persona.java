package com.softwareventas.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "persona")
public class Persona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_persona")
    private Integer idPersona;

    @NotNull(message = "El tipo de documento es obligatorio")
    @Column(name = "idtipo_documento", nullable = false)
    private Integer idtipoDocumento;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message = "El nombre solo admite letras, espacios, apóstrofos y guiones")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message = "El apellido solo admite letras, espacios, apóstrofos y guiones")
    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @NotBlank(message = "El n\u00famero de documento es obligatorio")
    @Size(min = 6, max = 20, message = "Entre 6 y 20 caracteres")
    @Pattern(regexp = "[A-Za-z0-9.-]{6,20}", message = "Usa entre 6 y 20 letras, números, puntos o guiones")
    @Column(name = "documentos", nullable = false, unique = true, length = 20)
    private String documentos;

    @Size(max = 15, message = "Máximo 15 dígitos")
    @Pattern(regexp = "^(?:\\s*|[0-9]{7,15})$", message = "Ingresa solo números, entre 7 y 15 dígitos")
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Email(message = "Email inv\u00e1lido")
    @Size(max = 150, message = "M\u00e1ximo 150 caracteres")
    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "fecha_nacimiento")
    private LocalDateTime fechaNacimiento;

    @Column(name = "genero", length = 1)
    private String genero;

    @Column(name = "id_tipopersona")
    private Integer idtipoPersona;

    @Column(name = "estado")
    private Boolean estado = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idtipo_documento", referencedColumnName = "idtipo_documento", insertable = false, updatable = false)
    private TipoDocumento tipoDocumento;

    public Persona() {}

    public Integer getIdPersona() { return idPersona; }
    public void setIdPersona(Integer idPersona) { this.idPersona = idPersona; }

    public Integer getIdtipoDocumento() { return idtipoDocumento; }
    public void setIdtipoDocumento(Integer idtipoDocumento) { this.idtipoDocumento = idtipoDocumento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getDocumentos() { return documentos; }
    public void setDocumentos(String documentos) { this.documentos = documentos; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDateTime getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDateTime fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }

    public Integer getIdtipoPersona() { return idtipoPersona; }
    public void setIdtipoPersona(Integer idtipoPersona) { this.idtipoPersona = idtipoPersona; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    @JsonIgnore
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }
}
