package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "direcciones")
public class Direccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_direccion")
    private Integer idDireccion;

    @NotBlank(message = "La direcci\u00f3n es obligatoria")
    @Size(max = 255, message = "M\u00e1ximo 255 caracteres")
    @Column(name = "direccion", nullable = false, length = 255)
    private String direccion;

    @Column(name = "id_distrito")
    private Integer idDistrito;

    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Column(name = "distrito", length = 100)
    private String distrito;

    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Column(name = "provincia", length = 100)
    private String provincia;

    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Column(name = "departamento", length = 100)
    private String departamento;

    @NotNull(message = "El tipo de direcci\u00f3n es obligatorio")
    @Column(name = "id_tipo_direccion")
    private Integer idTipoDireccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_tipo_direccion", referencedColumnName = "id_tipo_direccion", insertable = false, updatable = false)
    private TipoDireccion tipoDireccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", referencedColumnName = "id_cliente", insertable = false, updatable = false)
    private Cliente cliente;

    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "estado")
    private Boolean estado = true;

    public Direccion() {}

    public Integer getIdDireccion() { return idDireccion; }
    public void setIdDireccion(Integer idDireccion) { this.idDireccion = idDireccion; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public Integer getIdDistrito() { return idDistrito; }
    public void setIdDistrito(Integer idDistrito) { this.idDistrito = idDistrito; }

    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }

    public Integer getIdTipoDireccion() { return idTipoDireccion; }
    public void setIdTipoDireccion(Integer idTipoDireccion) { this.idTipoDireccion = idTipoDireccion; }

    public TipoDireccion getTipoDireccion() { return tipoDireccion; }
    public void setTipoDireccion(TipoDireccion tipoDireccion) { this.tipoDireccion = tipoDireccion; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}