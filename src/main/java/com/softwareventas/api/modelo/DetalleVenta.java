package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_ventas")
public class DetalleVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "iddetalle")
    private Integer iddetalle;

    @NotNull(message = "El comprobante es obligatorio")
    @Column(name = "idcomprobante")
    private Integer idcomprobante;

    @NotNull(message = "El producto es obligatorio")
    @Column(name = "idproducto")
    private Integer idproducto;

    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @DecimalMin(value = "0.0", message = "El subtotal no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "costo_unitario", nullable = false, precision = 12, scale = 2)
    private java.math.BigDecimal costoUnitario = java.math.BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcomprobante", referencedColumnName = "idcomprobante", insertable = false, updatable = false)
    @JsonIgnore
    private Comprobante comprobante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idproducto", referencedColumnName = "idproducto", insertable = false, updatable = false)
    @JsonIgnore
    private Producto producto;

    public DetalleVenta() {}

    public Integer getIddetalle() { return iddetalle; }
    public void setIddetalle(Integer iddetalle) { this.iddetalle = iddetalle; }

    public Integer getIdcomprobante() { return idcomprobante; }
    public void setIdcomprobante(Integer idcomprobante) { this.idcomprobante = idcomprobante; }

    public Integer getIdproducto() { return idproducto; }
    public void setIdproducto(Integer idproducto) { this.idproducto = idproducto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public java.math.BigDecimal getCostoUnitario() { return costoUnitario; }
    public void setCostoUnitario(java.math.BigDecimal costoUnitario) { this.costoUnitario = costoUnitario; }

    public Comprobante getComprobante() { return comprobante; }
    public void setComprobante(Comprobante comprobante) { this.comprobante = comprobante; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
}
