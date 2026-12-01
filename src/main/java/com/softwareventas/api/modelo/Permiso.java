package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "permisos")
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_permiso")
    private Integer idPermiso;

    @NotBlank(message = "El nombre del permiso es obligatorio")
    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Size(max = 200, message = "M\u00e1ximo 200 caracteres")
    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @NotBlank(message = "El recurso es obligatorio")
    @Size(max = 50, message = "M\u00e1ximo 50 caracteres")
    @Column(name = "recurso", nullable = false, length = 50)
    private String recurso;

    @NotBlank(message = "La acci\u00f3n es obligatoria")
    @Size(max = 20, message = "M\u00e1ximo 20 caracteres")
    @Column(name = "accion", nullable = false, length = 20)
    private String accion;

    @Column(name = "estado")
    private Boolean estado = true;

    public Permiso() {}

    public Integer getIdPermiso() { return idPermiso; }
    public void setIdPermiso(Integer idPermiso) { this.idPermiso = idPermiso; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getRecurso() { return recurso; }
    public void setRecurso(String recurso) { this.recurso = recurso; }

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}