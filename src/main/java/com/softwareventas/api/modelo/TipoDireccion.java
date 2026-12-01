package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tipo_de_direccion")
public class TipoDireccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_direccion")
    private Integer idTipoDireccion;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "M\u00e1ximo 50 caracteres")
    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "estado")
    private Boolean estado = true;

    public TipoDireccion() {}

    public Integer getIdTipoDireccion() { return idTipoDireccion; }
    public void setIdTipoDireccion(Integer idTipoDireccion) { this.idTipoDireccion = idTipoDireccion; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}