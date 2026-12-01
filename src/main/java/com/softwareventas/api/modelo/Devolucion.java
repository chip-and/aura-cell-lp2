package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "devoluciones")
public class Devolucion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_devolucion")
    private Integer id;
    @Column(name = "id_venta", nullable = false)
    private Integer idVenta;
    @Column(nullable = false, length = 500)
    private String motivo;
    @Column(name = "usuario", length = 100)
    private String usuario;
    @Column(name = "importe_devolucion", nullable = false, precision = 14, scale = 2)
    private java.math.BigDecimal importeDevolucion = java.math.BigDecimal.ZERO;
    @Column(name = "importe_reembolsado", nullable = false, precision = 14, scale = 2)
    private java.math.BigDecimal importeReembolsado = java.math.BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_reembolso", length = 20)
    private MovimientoCaja.MetodoPago metodoReembolso;
    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDateTime fecha;
    @PrePersist void crearFecha() { fecha = LocalDateTime.now(); }
    public Integer getId() { return id; }
    public Integer getIdVenta() { return idVenta; }
    public void setIdVenta(Integer idVenta) { this.idVenta = idVenta; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public java.math.BigDecimal getImporteDevolucion() { return importeDevolucion; }
    public void setImporteDevolucion(java.math.BigDecimal importeDevolucion) { this.importeDevolucion = importeDevolucion; }
    public java.math.BigDecimal getImporteReembolsado() { return importeReembolsado; }
    public void setImporteReembolsado(java.math.BigDecimal importeReembolsado) { this.importeReembolsado = importeReembolsado; }
    public MovimientoCaja.MetodoPago getMetodoReembolso() { return metodoReembolso; }
    public void setMetodoReembolso(MovimientoCaja.MetodoPago metodoReembolso) { this.metodoReembolso = metodoReembolso; }
    public LocalDateTime getFecha() { return fecha; }
}
