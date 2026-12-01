package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idproducto")
    private Integer idproducto;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "M\u00e1ximo 150 caracteres")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @NotNull(message = "La marca es obligatoria")
    @Column(name = "idmarca")
    private Integer idmarca;

    @NotNull(message = "La categor\u00eda es obligatoria")
    @Column(name = "idcategoria")
    private Integer idcategoria;

    @Column(name = "idpresentacion")
    private Integer idpresentacion;

    @Column(name = "idunidad_medida")
    private Integer idunidadMedida;

    @NotBlank(message = "El c\u00f3digo es obligatorio")
    @Size(max = 50, message = "M\u00e1ximo 50 caracteres")
    @Column(name = "codigo", nullable = false, unique = true, length = 50)
    private String codigo;

    @DecimalMin(value = "0.0", inclusive = false, message = "La cantidad debe ser mayor a 0")
    @Column(name = "cantidad_total", nullable = false)
    private Double cantidadTotal;

    @DecimalMin(value = "0.0", message = "El stock m\u00ednimo no puede ser negativo")
    @Column(name = "stock_minimo", nullable = false)
    private Double stockMinimo;

    @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
    @Column(name = "ultimo_precio_compra")
    private Double ultimoPrecioCompra;

    @DecimalMin(value = "0.0", message = "El precio de venta no puede ser negativo")
    @Column(name = "precio_venta", nullable = false)
    private Double precioVenta = 0.0;

    @Column(name = "activo")
    private Boolean activo = true;

    // Relaciones
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idmarca", referencedColumnName = "id_marca", insertable = false, updatable = false)
    @JsonIgnore
    private Marca marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcategoria", referencedColumnName = "id_categoria", insertable = false, updatable = false)
    @JsonIgnore
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idpresentacion", referencedColumnName = "id_presentacion", insertable = false, updatable = false)
    @JsonIgnore
    private Presentacion presentacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idunidad_medida", referencedColumnName = "id_unidad_medida", insertable = false, updatable = false)
    @JsonIgnore
    private UnidadMedida unidadMedida;

    public Producto() {}

    // Getters y Setters
    public Integer getIdproducto() { return idproducto; }
    public void setIdproducto(Integer idproducto) { this.idproducto = idproducto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getIdmarca() { return idmarca; }
    public void setIdmarca(Integer idmarca) { this.idmarca = idmarca; }

    public Integer getIdcategoria() { return idcategoria; }
    public void setIdcategoria(Integer idcategoria) { this.idcategoria = idcategoria; }

    public Integer getIdpresentacion() { return idpresentacion; }
    public void setIdpresentacion(Integer idpresentacion) { this.idpresentacion = idpresentacion; }

    public Integer getIdunidadMedida() { return idunidadMedida; }
    public void setIdunidadMedida(Integer idunidadMedida) { this.idunidadMedida = idunidadMedida; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Double getCantidadTotal() { return cantidadTotal; }
    public void setCantidadTotal(Double cantidadTotal) { this.cantidadTotal = cantidadTotal; }

    public Double getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Double stockMinimo) { this.stockMinimo = stockMinimo; }

    public Double getUltimoPrecioCompra() { return ultimoPrecioCompra; }
    public void setUltimoPrecioCompra(Double ultimoPrecioCompra) { this.ultimoPrecioCompra = ultimoPrecioCompra; }

    public Double getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(Double precioVenta) { this.precioVenta = precioVenta; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public Marca getMarca() { return marca; }
    public void setMarca(Marca marca) { this.marca = marca; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Presentacion getPresentacion() { return presentacion; }
    public void setPresentacion(Presentacion presentacion) { this.presentacion = presentacion; }

    public UnidadMedida getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(UnidadMedida unidadMedida) { this.unidadMedida = unidadMedida; }
}
