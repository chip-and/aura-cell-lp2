package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento_caja")
public class MovimientoCaja {
    public enum Tipo { INGRESO, EGRESO }
    public enum Origen { APERTURA, VENTA, MANUAL, DEVOLUCION, ANULACION }
    public enum MetodoPago { EFECTIVO, TARJETA, TRANSFERENCIA, YAPE, PLIN, CHEQUE, OTRO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento_caja")
    private Long idMovimientoCaja;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_caja_turno", nullable = false)
    private CajaTurno turno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private Tipo tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "origen", nullable = false, length = 20)
    private Origen origen;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private MetodoPago metodoPago;

    @Column(name = "moneda", nullable = false, length = 3)
    private String moneda;

    @Column(name = "monto", nullable = false, precision = 14, scale = 2)
    private BigDecimal monto;

    @Column(name = "concepto", nullable = false, length = 180)
    private String concepto;

    @Column(name = "id_venta", unique = true)
    private Integer idVenta;

    @Column(name = "id_devolucion", unique = true)
    private Integer idDevolucion;

    @Column(name = "id_movimiento_reversado", unique = true)
    private Long idMovimientoReversado;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist void crearFecha() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); }

    public Long getIdMovimientoCaja() { return idMovimientoCaja; }
    public CajaTurno getTurno() { return turno; }
    public void setTurno(CajaTurno turno) { this.turno = turno; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public Origen getOrigen() { return origen; }
    public void setOrigen(Origen origen) { this.origen = origen; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public String getConcepto() { return concepto; }
    public void setConcepto(String concepto) { this.concepto = concepto; }
    public Integer getIdVenta() { return idVenta; }
    public void setIdVenta(Integer idVenta) { this.idVenta = idVenta; }
    public Integer getIdDevolucion() { return idDevolucion; }
    public void setIdDevolucion(Integer idDevolucion) { this.idDevolucion = idDevolucion; }
    public Long getIdMovimientoReversado() { return idMovimientoReversado; }
    public void setIdMovimientoReversado(Long idMovimientoReversado) { this.idMovimientoReversado = idMovimientoReversado; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
