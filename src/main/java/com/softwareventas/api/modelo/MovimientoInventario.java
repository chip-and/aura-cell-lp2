package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimientos_inventario")
public class MovimientoInventario {

    public enum TipoMovimiento {
        ENTRADA, SALIDA, TRANSFERENCIA, AJUSTE
    }

    public enum OrigenMovimiento {
        COMPRA, VENTA, DEVOLUCION_CLIENTE, DEVOLUCION_PROVEEDOR,
        AJUSTE_INVENTARIO, TRANSFERENCIA, INICIAL, RESERVA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Integer idMovimiento;

    @NotNull(message = "El tipo de movimiento es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimiento", nullable = false, length = 20)
    private TipoMovimiento tipoMovimiento;

    @NotNull(message = "El origen es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "origen", nullable = false, length = 20)
    private OrigenMovimiento origen;

    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "id_celular")
    private Integer idCelular;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor a 0")
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "costo_total", precision = 12, scale = 2)
    private BigDecimal costoTotal;

    @NotNull(message = "El origen del movimiento es obligatorio")
    @Column(name = "documento_referencia_tipo", length = 20)
    private String documentoReferenciaTipo;

    @Column(name = "documento_referencia_id")
    private Integer documentoReferenciaId;

    @Size(max = 500, message = "M\u00e1ximo 500 caracteres")
    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "fecha_movimiento", nullable = false, updatable = false)
    private LocalDateTime fechaMovimiento;

    @Column(name = "stock_anterior")
    private Integer stockAnterior;

    @Column(name = "stock_posterior")
    private Integer stockPosterior;

    @PrePersist
    protected void onCreate() {
        fechaMovimiento = LocalDateTime.now();
    }

    public MovimientoInventario() {}

    public Integer getIdMovimiento() { return idMovimiento; }
    public void setIdMovimiento(Integer idMovimiento) { this.idMovimiento = idMovimiento; }

    public TipoMovimiento getTipoMovimiento() { return tipoMovimiento; }
    public void setTipoMovimiento(TipoMovimiento tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }

    public OrigenMovimiento getOrigen() { return origen; }
    public void setOrigen(OrigenMovimiento origen) { this.origen = origen; }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public Integer getIdCelular() { return idCelular; }
    public void setIdCelular(Integer idCelular) { this.idCelular = idCelular; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getCostoTotal() { return costoTotal; }
    public void setCostoTotal(BigDecimal costoTotal) { this.costoTotal = costoTotal; }

    public String getDocumentoReferenciaTipo() { return documentoReferenciaTipo; }
    public void setDocumentoReferenciaTipo(String documentoReferenciaTipo) { this.documentoReferenciaTipo = documentoReferenciaTipo; }

    public Integer getDocumentoReferenciaId() { return documentoReferenciaId; }
    public void setDocumentoReferenciaId(Integer documentoReferenciaId) { this.documentoReferenciaId = documentoReferenciaId; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }

    public LocalDateTime getFechaMovimiento() { return fechaMovimiento; }
    public void setFechaMovimiento(LocalDateTime fechaMovimiento) { this.fechaMovimiento = fechaMovimiento; }

    public Integer getStockAnterior() { return stockAnterior; }
    public void setStockAnterior(Integer stockAnterior) { this.stockAnterior = stockAnterior; }

    public Integer getStockPosterior() { return stockPosterior; }
    public void setStockPosterior(Integer stockPosterior) { this.stockPosterior = stockPosterior; }
}
