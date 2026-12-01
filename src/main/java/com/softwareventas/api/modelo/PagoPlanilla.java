package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago_planilla")
public class PagoPlanilla {
    public enum Metodo { EFECTIVO, TRANSFERENCIA, YAPE, PLIN, CHEQUE, OTRO }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago_planilla")
    private Integer idPagoPlanilla;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_detalle_planilla", nullable = false)
    private DetallePlanilla detalle;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_registra", nullable = false)
    private Usuario usuarioRegistra;
    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;
    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;
    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false, length = 20)
    private Metodo metodoPago;
    @Column(name = "referencia", length = 100)
    private String referencia;
    @Column(name = "observaciones", length = 250)
    private String observaciones;
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
    @PrePersist protected void alCrear() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); }

    public Integer getIdPagoPlanilla() { return idPagoPlanilla; }
    public DetallePlanilla getDetalle() { return detalle; }
    public void setDetalle(DetallePlanilla detalle) { this.detalle = detalle; }
    public Usuario getUsuarioRegistra() { return usuarioRegistra; }
    public void setUsuarioRegistra(Usuario usuarioRegistra) { this.usuarioRegistra = usuarioRegistra; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public Metodo getMetodoPago() { return metodoPago; }
    public void setMetodoPago(Metodo metodoPago) { this.metodoPago = metodoPago; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
