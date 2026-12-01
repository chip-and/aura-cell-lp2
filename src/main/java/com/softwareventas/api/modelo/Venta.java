package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "venta")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idventa")
    private Integer idventa;

    @NotNull(message = "El comprobante es obligatorio")
    @Column(name = "idcomprobante")
    private Integer idcomprobante;

    @NotNull(message = "El cliente es obligatorio")
    @Column(name = "idcliente")
    private Integer idcliente;

    @NotNull(message = "La serie es obligatoria")
    @Column(name = "idserie")
    private Integer idserie;

    @NotNull(message = "El tipo de comprobante es obligatorio")
    @Column(name = "idtipo_comprobantes")
    private Integer idtipoComprobantes;

    @Size(max = 10, message = "M\u00e1ximo 10 caracteres")
    @Column(name = "moneda", length = 10)
    private String moneda;

    @DecimalMin(value = "0.0", inclusive = false, message = "El total debe ser mayor a 0")
    @Column(name = "total", precision = 12, scale = 2)
    private BigDecimal total;

    @DecimalMin(value = "0.0", message = "El IGV no puede ser negativo")
    @Column(name = "igv", precision = 12, scale = 2)
    private BigDecimal igv;

    @Column(name = "estado")
    private Boolean estado;

    @Column(name = "fecha")
    private Timestamp fecha;

    @Column(name = "fecha_garantia_hasta")
    private LocalDate fechaGarantiaHasta;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", length = 20)
    private MovimientoCaja.MetodoPago metodoPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcliente", referencedColumnName = "id_cliente", insertable = false, updatable = false)
    @JsonIgnore
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcomprobante", referencedColumnName = "idcomprobante", insertable = false, updatable = false)
    @JsonIgnore
    private Comprobante comprobante;

    public Venta() {}

    public Integer getIdventa() { return idventa; }
    public void setIdventa(Integer idventa) { this.idventa = idventa; }

    public Integer getIdcomprobante() { return idcomprobante; }
    public void setIdcomprobante(Integer idcomprobante) { this.idcomprobante = idcomprobante; }

    public Integer getIdcliente() { return idcliente; }
    public void setIdcliente(Integer idcliente) { this.idcliente = idcliente; }

    public Integer getIdserie() { return idserie; }
    public void setIdserie(Integer idserie) { this.idserie = idserie; }

    public Integer getIdtipoComprobantes() { return idtipoComprobantes; }
    public void setIdtipoComprobantes(Integer idtipoComprobantes) { this.idtipoComprobantes = idtipoComprobantes; }

    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }
    public LocalDate getFechaGarantiaHasta() { return fechaGarantiaHasta; }
    public void setFechaGarantiaHasta(LocalDate fechaGarantiaHasta) { this.fechaGarantiaHasta = fechaGarantiaHasta; }
    public MovimientoCaja.MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MovimientoCaja.MetodoPago metodoPago) { this.metodoPago = metodoPago; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Comprobante getComprobante() { return comprobante; }
    public void setComprobante(Comprobante comprobante) { this.comprobante = comprobante; }
}
