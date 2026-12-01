package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.SolicitudReserva;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ConfirmarPagoReservaRequest(
        @NotNull SolicitudReserva.MetodoPago metodoPago,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal montoPagado,
        @NotBlank @Size(max = 100) String referenciaPago,
        @AssertTrue boolean pagoVerificado
) {}
