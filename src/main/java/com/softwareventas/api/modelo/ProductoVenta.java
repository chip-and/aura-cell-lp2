/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.modelo;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "vw_productos_venta")
@Immutable
public class ProductoVenta {

    @Id
    private Integer idproducto;

    private String codigo;
    private String nombre;
    private String unidad_medida;
    private String nombremarca;
    private String nombrecategoria;
    private String nombrepresentacion;
    private Double cantidad_total;
    private Double precio_venta;

    public ProductoVenta() {}

    public Integer getIdproducto() { return idproducto; }
    public void setIdproducto(Integer idproducto) { this.idproducto = idproducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidad_medida() { return unidad_medida; }
    public void setUnidad_medida(String unidad_medida) { this.unidad_medida = unidad_medida; }

    public String getNombremarca() { return nombremarca; }
    public void setNombremarca(String nombremarca) { this.nombremarca = nombremarca; }

    public String getNombrecategoria() { return nombrecategoria; }
    public void setNombrecategoria(String nombrecategoria) { this.nombrecategoria = nombrecategoria; }

    public String getNombrepresentacion() { return nombrepresentacion; }
    public void setNombrepresentacion(String nombrepresentacion) { this.nombrepresentacion = nombrepresentacion; }

    public Double getCantidad_total() { return cantidad_total; }
    public void setCantidad_total(Double cantidad_total) { this.cantidad_total = cantidad_total; }

    public Double getPrecio_venta() { return precio_venta; }
    public void setPrecio_venta(Double precio_venta) { this.precio_venta = precio_venta; }
}
