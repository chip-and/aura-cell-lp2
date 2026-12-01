package com.softwareventas.api.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "preferencias_usuario")
public class PreferenciasUsuario {

    @Id
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "notificaciones_habilitadas", nullable = false)
    private Boolean notificacionesHabilitadas = true;

    @Column(name = "notificar_ventas", nullable = false)
    private Boolean notificarVentas = true;

    @Column(name = "notificar_stock_bajo", nullable = false)
    private Boolean notificarStockBajo = true;

    @Column(name = "sonido_notificaciones", nullable = false)
    private Boolean sonidoNotificaciones = false;

    @Column(name = "tema", nullable = false, length = 12)
    private String tema = "system";

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    @PreUpdate
    void actualizarFecha() {
        fechaActualizacion = LocalDateTime.now();
    }

    public Integer getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
    public Boolean getNotificacionesHabilitadas() { return notificacionesHabilitadas; }
    public void setNotificacionesHabilitadas(Boolean notificacionesHabilitadas) { this.notificacionesHabilitadas = notificacionesHabilitadas; }
    public Boolean getNotificarVentas() { return notificarVentas; }
    public void setNotificarVentas(Boolean notificarVentas) { this.notificarVentas = notificarVentas; }
    public Boolean getNotificarStockBajo() { return notificarStockBajo; }
    public void setNotificarStockBajo(Boolean notificarStockBajo) { this.notificarStockBajo = notificarStockBajo; }
    public Boolean getSonidoNotificaciones() { return sonidoNotificaciones; }
    public void setSonidoNotificaciones(Boolean sonidoNotificaciones) { this.sonidoNotificaciones = sonidoNotificaciones; }
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
