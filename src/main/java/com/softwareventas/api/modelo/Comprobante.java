package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "comprobante", uniqueConstraints = @UniqueConstraint(name = "uk_comprobante_serie_numero", columnNames = {"idserie", "numero"}))
public class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idcomprobante")
    private Integer idcomprobante;

    @NotNull(message = "La serie es obligatoria")
    @Column(name = "idserie")
    private Integer idserie;

    @NotBlank(message = "El n\u00famero es obligatorio")
    @Size(max = 8, message = "M\u00e1ximo 8 caracteres")
    @Column(name = "numero", length = 8, nullable = false)
    private String numero;

    @Column(name = "fecha")
    private Timestamp fecha;

    @Size(max = 10, message = "M\u00e1ximo 10 caracteres")
    @Column(name = "moneda", length = 10)
    private String moneda;

    @NotNull(message = "El tipo de comprobante es obligatorio")
    @Column(name = "idtipo_comprobantes")
    private Integer idtipoComprobantes;

    @DecimalMin(value = "0.0", message = "El IGV no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "igv", precision = 12, scale = 2)
    private BigDecimal igv;

    @DecimalMin(value = "0.0", message = "El importe no puede ser negativo")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "importe", precision = 12, scale = 2)
    private BigDecimal importe;

    @NotNull(message = "El cliente es obligatorio")
    @Column(name = "idcliente")
    private Integer idcliente;

    @Column(name = "estado")
    private Boolean estado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcliente", referencedColumnName = "id_cliente", insertable = false, updatable = false)
    @JsonIgnore
    private Cliente cliente;

    @OneToMany(mappedBy = "comprobante", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<DetalleVenta> detalles;

    public Comprobante() {}

    public Integer getIdcomprobante() { return idcomprobante; }
    public void setIdcomprobante(Integer idcomprobante) { this.idcomprobante = idcomprobante; }

    public Integer getIdserie() { return idserie; }
    public void setIdserie(Integer idserie) { this.idserie = idserie; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public String getMoneda() { return moneda; }
    public void setMoneda(String moneda) { this.moneda = moneda; }

    public Integer getIdtipoComprobantes() { return idtipoComprobantes; }
    public void setIdtipoComprobantes(Integer idtipoComprobantes) { this.idtipoComprobantes = idtipoComprobantes; }

    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }

    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }

    public Integer getIdcliente() { return idcliente; }
    public void setIdcliente(Integer idcliente) { this.idcliente = idcliente; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }
}
