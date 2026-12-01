/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "vista_productos")
@Immutable
public class Vistaproductos {

    @Id
    @Column(name="idproducto")
    private Integer idproducto;

    @Column(name="codigo")
    private String codigo;

    @Column(name="nombre")
    private String nombre;

    @Column(name="unidad_medida")
    private String unidadMedida;

    @Column(name="nombremarca")
    private String nombreMarca;

    @Column(name="nombrecategoria")
    private String nombreCategoria;

    @Column(name="nombrepresentacion")
    private String nombrePresentacion;

    @Column(name="cantidad_total")
    private Double cantidadTotal;

    @Column(name="stock_minimo")
    private Double stockMinimo;

    @Column(name="ultimo_precio_compra")
    private Double ultimoPrecioCompra;

    @Column(name="precio_venta")
    private Double precioVenta;

    public Vistaproductos(){}

    public Integer getIdproducto() { return idproducto; }
    public void setIdproducto(Integer idproducto) { this.idproducto = idproducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidadMedida) { this.unidadMedida = unidadMedida; }

    public String getNombreMarca() { return nombreMarca; }
    public void setNombreMarca(String nombreMarca) { this.nombreMarca = nombreMarca; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getNombrePresentacion() { return nombrePresentacion; }
    public void setNombrePresentacion(String nombrePresentacion) { this.nombrePresentacion = nombrePresentacion; }

    public Double getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(Double cantidadTotal) { this.cantidadTotal = cantidadTotal; }

    public Double getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Double stockMinimo) { this.stockMinimo = stockMinimo; }

    public Double getUltimoPrecioCompra() { return ultimoPrecioCompra; }
    public void setUltimoPrecioCompra(Double ultimoPrecioCompra) { this.ultimoPrecioCompra = ultimoPrecioCompra; }

    public Double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(Double precioVenta) { this.precioVenta = precioVenta; }
}
