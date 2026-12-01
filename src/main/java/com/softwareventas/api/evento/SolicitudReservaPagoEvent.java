package com.softwareventas.api.evento;

public record SolicitudReservaPagoEvent(
        String telefono,
        String email,
        boolean aceptaContacto,
        String nombreCliente,
        String codigoSolicitud,
        String titulo,
        String mensajeCliente,
        String mensajeNegocio
) {}
