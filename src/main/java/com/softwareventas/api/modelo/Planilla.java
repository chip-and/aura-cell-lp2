package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "planillas", uniqueConstraints = @UniqueConstraint(name = "uk_planillas_periodo", columnNames = {"periodo_anio", "periodo_mes"}))
public class Planilla {
    public enum Estado { BORRADOR, APROBADA, EN_PAGO, PAGADA }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_planilla")
    private Integer idPlanilla;

    @Column(name = "periodo_anio", nullable = false)
    private Integer periodoAnio;

    @Column(name = "periodo_mes", nullable = false)
    private Integer periodoMes;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private Estado estado = Estado.BORRADOR;

    @Column(name = "total_sueldo_base", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalSueldoBase = BigDecimal.ZERO;

    @Column(name = "total_bonificaciones", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalBonificaciones = BigDecimal.ZERO;

    @Column(name = "total_descuentos", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalDescuentos = BigDecimal.ZERO;

    @Column(name = "total_neto", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalNeto = BigDecimal.ZERO;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_creador", nullable = false)
    private Usuario creador;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_aprobador")
    private Usuario aprobador;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "fecha_pago_completo")
    private LocalDateTime fechaPagoCompleto;

    @PrePersist protected void alCrear() { if (fechaCreacion == null) fechaCreacion = LocalDateTime.now(); }

    public Integer getIdPlanilla() { return idPlanilla; }
    public Integer getPeriodoAnio() { return periodoAnio; }
    public void setPeriodoAnio(Integer periodoAnio) { this.periodoAnio = periodoAnio; }
    public Integer getPeriodoMes() { return periodoMes; }
    public void setPeriodoMes(Integer periodoMes) { this.periodoMes = periodoMes; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public BigDecimal getTotalSueldoBase() { return totalSueldoBase; }
    public void setTotalSueldoBase(BigDecimal totalSueldoBase) { this.totalSueldoBase = totalSueldoBase; }
    public BigDecimal getTotalBonificaciones() { return totalBonificaciones; }
    public void setTotalBonificaciones(BigDecimal totalBonificaciones) { this.totalBonificaciones = totalBonificaciones; }
    public BigDecimal getTotalDescuentos() { return totalDescuentos; }
    public void setTotalDescuentos(BigDecimal totalDescuentos) { this.totalDescuentos = totalDescuentos; }
    public BigDecimal getTotalNeto() { return totalNeto; }
    public void setTotalNeto(BigDecimal totalNeto) { this.totalNeto = totalNeto; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public Usuario getCreador() { return creador; }
    public void setCreador(Usuario creador) { this.creador = creador; }
    public Usuario getAprobador() { return aprobador; }
    public void setAprobador(Usuario aprobador) { this.aprobador = aprobador; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaAprobacion() { return fechaAprobacion; }
    public void setFechaAprobacion(LocalDateTime fechaAprobacion) { this.fechaAprobacion = fechaAprobacion; }
    public LocalDateTime getFechaPagoCompleto() { return fechaPagoCompleto; }
    public void setFechaPagoCompleto(LocalDateTime fechaPagoCompleto) { this.fechaPagoCompleto = fechaPagoCompleto; }
}
