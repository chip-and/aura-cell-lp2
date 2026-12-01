package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_sueldo_trabajador", uniqueConstraints = @UniqueConstraint(name = "uk_historial_sueldo_fecha", columnNames = {"id_trabajador", "fecha_vigencia"}))
public class HistorialSueldoTrabajador {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial_sueldo")
    private Integer idHistorialSueldo;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_trabajador", nullable = false)
    private Trabajador trabajador;
    @Column(name = "sueldo", nullable = false, precision = 12, scale = 2)
    private BigDecimal sueldo;
    @Column(name = "fecha_vigencia", nullable = false)
    private LocalDate fechaVigencia;
    @Column(name = "motivo", nullable = false, length = 250)
    private String motivo;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_registra")
    private Usuario usuarioRegistra;
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
    @PrePersist protected void alCrear() { if (fechaRegistro == null) fechaRegistro = LocalDateTime.now(); }

    public Integer getIdHistorialSueldo() { return idHistorialSueldo; }
    public Trabajador getTrabajador() { return trabajador; }
    public void setTrabajador(Trabajador trabajador) { this.trabajador = trabajador; }
    public BigDecimal getSueldo() { return sueldo; }
    public void setSueldo(BigDecimal sueldo) { this.sueldo = sueldo; }
    public LocalDate getFechaVigencia() { return fechaVigencia; }
    public void setFechaVigencia(LocalDate fechaVigencia) { this.fechaVigencia = fechaVigencia; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Usuario getUsuarioRegistra() { return usuarioRegistra; }
    public void setUsuarioRegistra(Usuario usuarioRegistra) { this.usuarioRegistra = usuarioRegistra; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
