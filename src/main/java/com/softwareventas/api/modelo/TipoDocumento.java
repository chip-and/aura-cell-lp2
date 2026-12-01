package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "tipode_documento")
public class TipoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idtipo_documento")
    private Integer idtipoDocumento;

    @NotBlank(message = "El nombre del documento es obligatorio")
    @Size(max = 50, message = "M\u00e1ximo 50 caracteres")
    @Column(name = "documento", nullable = false, unique = true, length = 50)
    private String documento;

    @Column(name = "estado")
    private Boolean estado = true;

    public TipoDocumento() {}

    public Integer getIdtipoDocumento() { return idtipoDocumento; }
    public void setIdtipoDocumento(Integer idtipoDocumento) { this.idtipoDocumento = idtipoDocumento; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public Boolean getEstado() { return estado; }
    public void setEstado(Boolean estado) { this.estado = estado; }
}