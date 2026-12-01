package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.SolicitudReserva;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ReportarPagoReservaRequest(
        @NotBlank @Pattern(regexp = "[0-9]{7,15}", message = "El teléfono debe contener solo 7 a 15 dígitos.")
        String telefono,
        @NotNull SolicitudReserva.MetodoPago metodoPago,
        @NotBlank @Size(max = 100) String referenciaPago,
        @Pattern(regexp = "^$|[0-9]{4}", message = "Escribe solo los últimos 4 dígitos de la tarjeta.")
        String ultimos4Tarjeta
) {}
