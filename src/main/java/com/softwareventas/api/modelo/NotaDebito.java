package com.softwareventas.api.modelo;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "nota_debito", uniqueConstraints = @UniqueConstraint(name = "uk_nota_debito_serie_numero", columnNames = {"serie", "numero"}))
public class NotaDebito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nota_debito")
    private Integer idNotaDebito;

    @Column(name = "serie", nullable = false, length = 4)
    private String serie;

    @Column(name = "numero", nullable = false, length = 8)
    private String numero;

    @Column(name = "id_comprobante_origen", nullable = false)
    private Integer idComprobanteOrigen;

    @Column(name = "motivo", nullable = false, length = 250)
    private String motivo;

    @Column(name = "moneda", nullable = false, length = 10)
    private String moneda;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "igv", nullable = false, precision = 12, scale = 2)
    private BigDecimal igv;

    @Column(name = "importe_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal importeTotal;

    @Column(name = "fecha_emision", nullable = false, updatable = false)
    private Timestamp fechaEmision;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    @JsonManagedReference
    @OneToMany(mappedBy = "notaDebito", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetalleNotaDebito> detalles = new ArrayList<>();

    @PrePersist
    protected void onCreate() { fechaEmision = new Timestamp(System.currentTimeMillis()); }

    public Integer getIdNotaDebito() { return idNotaDebito; }
    public void setIdNotaDebito(Integer id) { this.idNotaDebito = id; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Integer getIdComprobanteOrigen() { return idComprobanteOrigen; }
    public void setIdComprobanteOrigen(Integer id) { this.idComprobanteOrigen = id; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    public BigDecimal getImporteTotal() { return importeTotal; }
    public void setImporteTotal(BigDecimal importeTotal) { this.importeTotal = importeTotal; }
    public Timestamp getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(Timestamp fechaEmision) { this.fechaEmision = fechaEmision; }
    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
    public List<DetalleNotaDebito> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleNotaDebito> detalles) { this.detalles = detalles; }
}
