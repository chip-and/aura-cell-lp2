package com.softwareventas.api.modelo;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "compras")
public class Compra {
    public enum Estado { REGISTRADA, ANULADA }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id_compra") private Integer idCompra;
    @Column(name = "numero_compra", nullable = false, unique = true, length = 40) private String numeroCompra;
    @Column(name = "id_proveedor", nullable = false) private Integer idProveedor;
    @Enumerated(EnumType.STRING) @Column(name = "estado", nullable = false, length = 20) private Estado estado = Estado.REGISTRADA;
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2) private BigDecimal subtotal;
    @Column(name = "igv", nullable = false, precision = 12, scale = 2) private BigDecimal igv;
    @Column(name = "total", nullable = false, precision = 12, scale = 2) private BigDecimal total;
    @Column(name = "observaciones", length = 500) private String observaciones;
    @Column(name = "fecha_compra", nullable = false, updatable = false) private LocalDateTime fechaCompra;
    @JsonManagedReference
    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleCompra> detalles = new ArrayList<>();
    @PrePersist protected void onCreate() { fechaCompra = LocalDateTime.now(); }
    public Integer getIdCompra() { return idCompra; }
    public void setIdCompra(Integer id) { idCompra = id; }
    public String getNumeroCompra() { return numeroCompra; }
    public void setNumeroCompra(String numero) { numeroCompra = numero; }
    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer id) { idProveedor = id; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public LocalDateTime getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(LocalDateTime fecha) { fechaCompra = fecha; }
    public List<DetalleCompra> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleCompra> detalles) { this.detalles = detalles; }
}
