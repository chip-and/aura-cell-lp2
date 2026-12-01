package com.softwareventas.api.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "catalogo_areas")
public class AreaTrabajador {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_area")
    private Integer idArea;
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    public Integer getIdArea() { return idArea; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
