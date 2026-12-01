package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "concepto_detalle_planilla")
public class ConceptoDetallePlanilla {
    public enum Tipo { BONIFICACION, DESCUENTO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_concepto_detalle_planilla")
    private Integer idConceptoDetallePlanilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_detalle_planilla", nullable = false)
    private DetallePlanilla detalle;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private Tipo tipo;

    @Column(name = "descripcion", nullable = false, length = 120)
    private String descripcion;

    @Column(name = "monto", nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    void registrarFecha() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); }

    public Integer getIdConceptoDetallePlanilla() { return idConceptoDetallePlanilla; }
    public DetallePlanilla getDetalle() { return detalle; }
    public void setDetalle(DetallePlanilla detalle) { this.detalle = detalle; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
