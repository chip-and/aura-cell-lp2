package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
public class Auditoria {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria") private Long id;
    @Column(nullable = false, length = 100) private String usuario;
    @Column(nullable = false, length = 80) private String accion;
    @Column(nullable = false, length = 80) private String entidad;
    @Column(name = "entidad_id") private Integer entidadId;
    @Column(columnDefinition = "TEXT") private String detalle;
    @Column(nullable = false, updatable = false) private LocalDateTime fecha;
    @PrePersist void crearFecha() { fecha = LocalDateTime.now(); }
    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getEntidad() { return entidad; }
    public void setEntidad(String entidad) { this.entidad = entidad; }
    public Integer getEntidadId() { return entidadId; }
    public void setEntidadId(Integer entidadId) { this.entidadId = entidadId; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public LocalDateTime getFecha() { return fecha; }
}
