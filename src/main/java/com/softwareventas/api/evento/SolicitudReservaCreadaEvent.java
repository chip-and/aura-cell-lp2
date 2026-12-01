package com.softwareventas.api.evento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudReservaCreadaEvent(
        String telefono,
        String email,
        boolean aceptaContacto,
        String nombreCliente,
        String codigoSolicitud,
        String producto,
        Integer cantidad,
        BigDecimal montoEstimado,
        LocalDateTime fechaExpiracion) {}
