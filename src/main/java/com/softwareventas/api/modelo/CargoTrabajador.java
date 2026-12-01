package com.softwareventas.api.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "catalogo_cargos")
public class CargoTrabajador {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cargo")
    private Integer idCargo;
    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    public Integer getIdCargo() { return idCargo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
