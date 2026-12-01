package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "celulares")
public class Celular {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_celular")
    private Integer idCelular;

    @Column(name = "modelo", nullable = false, length = 150)
    private String modelo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_marca", nullable = false)
    @JsonIgnore
    private Marca marca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    @JsonIgnore
    private Categoria categoria;

    @Column(name = "codigo", unique = true, length = 50)
    private String codigo;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    // Especificaciones técnicas
    @Column(name = "pantalla_pulgadas", precision = 3, scale = 1)
    private BigDecimal pantallaPulgadas;

    @Column(name = "resolucion", length = 50)
    private String resolucion;

    @Column(name = "procesador", length = 100)
    private String procesador;

    @Column(name = "ram_gb", nullable = false)
    private Integer ramGb;

    @Column(name = "almacenamiento_gb", nullable = false)
    private Integer almacenamientoGb;

    @Column(name = "camara_trasera_mp", precision = 4, scale = 1)
    private BigDecimal camaraTraseraMp;

    @Column(name = "camara_frontal_mp", precision = 4, scale = 1)
    private BigDecimal camaraFrontalMp;

    @Column(name = "bateria_mah")
    private Integer bateriaMah;

    @Column(name = "sistema_operativo", length = 50)
    private String sistemaOperativo;

    @Column(name = "color", length = 30)
    private String color;

    @Column(name = "peso_gramos")
    private Integer pesoGramos;

    @Column(name = "conectividad", length = 200)
    private String conectividad; // 5G, 4G, WiFi, Bluetooth, NFC, etc.

    // Precios e inventario
    @Column(name = "precio_compra", precision = 10, scale = 2)
    private BigDecimal precioCompra;

    @Column(name = "precio_venta", precision = 10, scale = 2, nullable = false)
    private BigDecimal precioVenta;

    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "stock_minimo")
    private Integer stockMinimo = 5;

    @Column(name = "imagen_principal", length = 500)
    private String imagenPrincipal;

    @Column(name = "imagenes_adicionales", columnDefinition = "TEXT")
    private String imagenesAdicionales; // URLs separadas por comas

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "destacado")
    private Boolean destacado = false;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = LocalDateTime.now();
    }

    public Celular() {
    }

    // Getters y Setters
    public Integer getIdCelular() {
        return idCelular;
    }

    public void setIdCelular(Integer idCelular) {
        this.idCelular = idCelular;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    @JsonProperty("idMarca")
    public Integer getIdMarca() {
        return marca == null ? null : marca.getIdMarca();
    }

    @JsonProperty("idCategoria")
    public Integer getIdCategoria() {
        return categoria == null ? null : categoria.getIdCategoria();
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPantallaPulgadas() {
        return pantallaPulgadas;
    }

    public void setPantallaPulgadas(BigDecimal pantallaPulgadas) {
        this.pantallaPulgadas = pantallaPulgadas;
    }

    public String getResolucion() {
        return resolucion;
    }

    public void setResolucion(String resolucion) {
        this.resolucion = resolucion;
    }

    public String getProcesador() {
        return procesador;
    }

    public void setProcesador(String procesador) {
        this.procesador = procesador;
    }

    public Integer getRamGb() {
        return ramGb;
    }

    public void setRamGb(Integer ramGb) {
        this.ramGb = ramGb;
    }

    public Integer getAlmacenamientoGb() {
        return almacenamientoGb;
    }

    public void setAlmacenamientoGb(Integer almacenamientoGb) {
        this.almacenamientoGb = almacenamientoGb;
    }

    public BigDecimal getCamaraTraseraMp() {
        return camaraTraseraMp;
    }

    public void setCamaraTraseraMp(BigDecimal camaraTraseraMp) {
        this.camaraTraseraMp = camaraTraseraMp;
    }

    public BigDecimal getCamaraFrontalMp() {
        return camaraFrontalMp;
    }

    public void setCamaraFrontalMp(BigDecimal camaraFrontalMp) {
        this.camaraFrontalMp = camaraFrontalMp;
    }

    public Integer getBateriaMah() {
        return bateriaMah;
    }

    public void setBateriaMah(Integer bateriaMah) {
        this.bateriaMah = bateriaMah;
    }

    public String getSistemaOperativo() {
        return sistemaOperativo;
    }

    public void setSistemaOperativo(String sistemaOperativo) {
        this.sistemaOperativo = sistemaOperativo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(Integer pesoGramos) {
        this.pesoGramos = pesoGramos;
    }

    public String getConectividad() {
        return conectividad;
    }

    public void setConectividad(String conectividad) {
        this.conectividad = conectividad;
    }

    public BigDecimal getPrecioCompra() {
        return precioCompra;
    }

    public void setPrecioCompra(BigDecimal precioCompra) {
        this.precioCompra = precioCompra;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getImagenPrincipal() {
        return imagenPrincipal;
    }

    public void setImagenPrincipal(String imagenPrincipal) {
        this.imagenPrincipal = imagenPrincipal;
    }

    public String getImagenesAdicionales() {
        return imagenesAdicionales;
    }

    public void setImagenesAdicionales(String imagenesAdicionales) {
        this.imagenesAdicionales = imagenesAdicionales;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Boolean getDestacado() {
        return destacado;
    }

    public void setDestacado(Boolean destacado) {
        this.destacado = destacado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
