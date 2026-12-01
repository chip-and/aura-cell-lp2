package com.softwareventas.api.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "proveedores")
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Integer id;

    @NotBlank @Size(max = 150)
    @Column(name = "empresa", nullable = false, length = 150)
    private String empresa;

    @NotBlank @Size(min = 2, max = 120)
    @Pattern(regexp = "^(?:|[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,119})$", message = "El contacto solo admite letras, espacios, apóstrofos y guiones")
    @Column(name = "contacto", length = 120)
    private String contacto;

    @Size(max = 30)
    @Column(name = "tipo_documento", length = 30)
    private String tipoDocumento = "RUC";

    @NotBlank @Size(max = 20) @Pattern(regexp = "[A-Za-z0-9.-]{1,20}", message = "Usa solo letras, números, puntos o guiones para el documento")
    @Column(name = "documento", nullable = false, unique = true, length = 20)
    private String documento;

    @Size(max = 100)
    @Column(name = "categoria", length = 100)
    private String categoria;

    @Size(max = 15)
    @Pattern(regexp = "^(?:|[0-9]{7,15})$", message = "Ingresa solo números, entre 7 y 15 dígitos")
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Email @Size(max = 150)
    @Column(name = "email", length = 150)
    private String email;

    @Size(max = 255)
    @Column(name = "direccion", length = 255)
    private String direccion;

    @Size(max = 100) @Column(name = "distrito", length = 100) private String distrito;
    @Size(max = 100) @Column(name = "provincia", length = 100) private String provincia;
    @Size(max = 100) @Column(name = "departamento", length = 100) private String departamento;
    @Column(name = "activo", nullable = false) private Boolean activo = true;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }
    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
