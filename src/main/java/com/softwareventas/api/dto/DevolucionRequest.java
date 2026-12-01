package com.softwareventas.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import com.softwareventas.api.modelo.MovimientoCaja;
import java.util.List;

public record DevolucionRequest(
        @NotBlank @Size(max = 500) String motivo,
        MovimientoCaja.MetodoPago metodoReembolso,
        @NotEmpty List<@Valid Item> items
) {
    public record Item(@NotNull Integer idDetalleVenta, @NotNull @Positive Integer cantidad) {}
}
