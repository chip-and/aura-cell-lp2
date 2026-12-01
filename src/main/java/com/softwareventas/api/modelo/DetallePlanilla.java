package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_planilla", uniqueConstraints = @UniqueConstraint(name = "uk_detalle_planilla_trabajador", columnNames = {"id_planilla", "id_trabajador"}))
public class DetallePlanilla {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_planilla")
    private Integer idDetallePlanilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_planilla", nullable = false)
    private Planilla planilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_trabajador", nullable = false)
    private Trabajador trabajador;

    @Column(name = "nombre_trabajador", nullable = false, length = 205)
    private String nombreTrabajador;
    @Column(name = "documento_trabajador", nullable = false, length = 20)
    private String documentoTrabajador;
    @Column(name = "cargo", nullable = false, length = 100)
    private String cargo;
    @Column(name = "sueldo_base", nullable = false, precision = 12, scale = 2)
    private BigDecimal sueldoBase;
    @Column(name = "bonificaciones", nullable = false, precision = 12, scale = 2)
    private BigDecimal bonificaciones = BigDecimal.ZERO;
    @Column(name = "descuentos", nullable = false, precision = 12, scale = 2)
    private BigDecimal descuentos = BigDecimal.ZERO;
    @Column(name = "neto_pagar", nullable = false, precision = 12, scale = 2)
    private BigDecimal netoPagar;
    @Column(name = "monto_pagado", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoPagado = BigDecimal.ZERO;
    @Column(name = "observaciones", length = 500)
    private String observaciones;

    public Integer getIdDetallePlanilla() { return idDetallePlanilla; }
    public Planilla getPlanilla() { return planilla; }
    public void setPlanilla(Planilla planilla) { this.planilla = planilla; }
    public Trabajador getTrabajador() { return trabajador; }
    public void setTrabajador(Trabajador trabajador) { this.trabajador = trabajador; }
    public String getNombreTrabajador() { return nombreTrabajador; }
    public void setNombreTrabajador(String nombreTrabajador) { this.nombreTrabajador = nombreTrabajador; }
    public String getDocumentoTrabajador() { return documentoTrabajador; }
    public void setDocumentoTrabajador(String documentoTrabajador) { this.documentoTrabajador = documentoTrabajador; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public BigDecimal getSueldoBase() { return sueldoBase; }
    public void setSueldoBase(BigDecimal sueldoBase) { this.sueldoBase = sueldoBase; }
    public BigDecimal getBonificaciones() { return bonificaciones; }
    public void setBonificaciones(BigDecimal bonificaciones) { this.bonificaciones = bonificaciones; }
    public BigDecimal getDescuentos() { return descuentos; }
    public void setDescuentos(BigDecimal descuentos) { this.descuentos = descuentos; }
    public BigDecimal getNetoPagar() { return netoPagar; }
    public void setNetoPagar(BigDecimal netoPagar) { this.netoPagar = netoPagar; }
    public BigDecimal getMontoPagado() { return montoPagado; }
    public void setMontoPagado(BigDecimal montoPagado) { this.montoPagado = montoPagado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
