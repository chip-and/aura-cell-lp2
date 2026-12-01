package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "configuracion")
public class Configuracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_configuracion")
    private Integer idConfiguracion;

    @NotBlank(message = "La clave es obligatoria")
    @Size(max = 100, message = "M\u00e1ximo 100 caracteres")
    @Column(name = "clave", nullable = false, unique = true, length = 100)
    private String clave;

    @Column(name = "valor", columnDefinition = "TEXT")
    private String valor;

    @Size(max = 200, message = "M\u00e1ximo 200 caracteres")
    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @NotBlank(message = "El tipo es obligatorio")
    @Size(max = 20, message = "M\u00e1ximo 20 caracteres")
    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "editable")
    private Boolean editable = true;

    public Configuracion() {}

    public Integer getIdConfiguracion() { return idConfiguracion; }
    public void setIdConfiguracion(Integer idConfiguracion) { this.idConfiguracion = idConfiguracion; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }

    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Boolean getEditable() { return editable; }
    public void setEditable(Boolean editable) { this.editable = editable; }

    public Boolean getValorBoolean() {
        return Boolean.parseBoolean(valor);
    }

    public Integer getValorInteger() {
        return Integer.parseInt(valor);
    }

    public Double getValorDouble() {
        return Double.parseDouble(valor);
    }
}