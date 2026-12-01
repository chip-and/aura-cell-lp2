package com.softwareventas.api.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trabajadores")
public class Trabajador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_trabajador")
    private Integer idTrabajador;

    @NotNull(message = "La persona es obligatoria")
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_persona", nullable = false, unique = true)
    private Persona persona;

    @NotBlank(message = "El cargo es obligatorio")
    @Size(max = 100)
    @Column(name = "cargo", nullable = false, length = 100)
    private String cargo;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cargo", nullable = false)
    private CargoTrabajador catalogoCargo;

    @Size(max = 100)
    @Column(name = "area", length = 100)
    private String area;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_area")
    private AreaTrabajador catalogoArea;

    @NotNull(message = "El sueldo es obligatorio")
    @DecimalMin(value = "0.00", message = "El sueldo no puede ser negativo")
    @Column(name = "sueldo", nullable = false, precision = 12, scale = 2)
    private BigDecimal sueldo = BigDecimal.ZERO;

    @NotNull(message = "La fecha de contratación es obligatoria")
    @Column(name = "fecha_contratacion", nullable = false)
    private LocalDate fechaContratacion;

    @Column(name = "fecha_vigencia_sueldo", nullable = false)
    private LocalDate fechaVigenciaSueldo;

    @Transient
    private String motivoCambioSueldo;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_notificaciones_habilitadas", nullable = false)
    private Boolean whatsappNotificacionesHabilitadas = false;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_consentimiento_fecha")
    private LocalDateTime whatsappConsentimientoFecha;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_telefono_autorizado", length = 20)
    private String whatsappTelefonoAutorizado;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_consentimiento_por")
    private Integer whatsappConsentimientoPor;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(name = "whatsapp_desactivado_fecha")
    private LocalDateTime whatsappDesactivadoFecha;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void alCrear() {
        fechaCreacion = LocalDateTime.now();
        fechaActualizacion = fechaCreacion;
    }

    @PreUpdate
    protected void alActualizar() { fechaActualizacion = LocalDateTime.now(); }

    public Integer getIdTrabajador() { return idTrabajador; }
    public void setIdTrabajador(Integer idTrabajador) { this.idTrabajador = idTrabajador; }
    public Persona getPersona() { return persona; }
    public void setPersona(Persona persona) { this.persona = persona; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public CargoTrabajador getCatalogoCargo() { return catalogoCargo; }
    public void setCatalogoCargo(CargoTrabajador catalogoCargo) { this.catalogoCargo = catalogoCargo; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public AreaTrabajador getCatalogoArea() { return catalogoArea; }
    public void setCatalogoArea(AreaTrabajador catalogoArea) { this.catalogoArea = catalogoArea; }
    public BigDecimal getSueldo() { return sueldo; }
    public void setSueldo(BigDecimal sueldo) { this.sueldo = sueldo; }
    public LocalDate getFechaContratacion() { return fechaContratacion; }
    public void setFechaContratacion(LocalDate fechaContratacion) { this.fechaContratacion = fechaContratacion; }
    public LocalDate getFechaVigenciaSueldo() { return fechaVigenciaSueldo; }
    public void setFechaVigenciaSueldo(LocalDate fechaVigenciaSueldo) { this.fechaVigenciaSueldo = fechaVigenciaSueldo; }
    public String getMotivoCambioSueldo() { return motivoCambioSueldo; }
    public void setMotivoCambioSueldo(String motivoCambioSueldo) { this.motivoCambioSueldo = motivoCambioSueldo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
    public Boolean getWhatsappNotificacionesHabilitadas() { return whatsappNotificacionesHabilitadas; }
    public void setWhatsappNotificacionesHabilitadas(Boolean habilitadas) { this.whatsappNotificacionesHabilitadas = habilitadas; }
    public LocalDateTime getWhatsappConsentimientoFecha() { return whatsappConsentimientoFecha; }
    public void setWhatsappConsentimientoFecha(LocalDateTime fecha) { this.whatsappConsentimientoFecha = fecha; }
    public String getWhatsappTelefonoAutorizado() { return whatsappTelefonoAutorizado; }
    public void setWhatsappTelefonoAutorizado(String telefono) { this.whatsappTelefonoAutorizado = telefono; }
    public Integer getWhatsappConsentimientoPor() { return whatsappConsentimientoPor; }
    public void setWhatsappConsentimientoPor(Integer usuario) { this.whatsappConsentimientoPor = usuario; }
    public LocalDateTime getWhatsappDesactivadoFecha() { return whatsappDesactivadoFecha; }
    public void setWhatsappDesactivadoFecha(LocalDateTime fecha) { this.whatsappDesactivadoFecha = fecha; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
