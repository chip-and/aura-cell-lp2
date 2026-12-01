package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.MovimientoCaja;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class CajaDtos {
    private CajaDtos() {}

    public record AperturaRequest(
        BigDecimal fondoPen,
        BigDecimal fondoUsd,
        @Size(max = 500) String observaciones
    ) {}

    public record MovimientoRequest(
        @NotNull MovimientoCaja.Tipo tipo,
        @NotNull MovimientoCaja.MetodoPago metodoPago,
        @NotBlank @Pattern(regexp = "PEN|USD") String moneda,
        @NotNull @DecimalMin("0.01") BigDecimal monto,
        @NotBlank @Size(min = 3, max = 180) String concepto
    ) {}

    public record CierreRequest(
        @NotNull @DecimalMin("0.00") BigDecimal contadoPen,
        @NotNull @DecimalMin("0.00") BigDecimal contadoUsd,
        @Size(max = 500) String observaciones
    ) {}

    public record SaldoMonedaDto(String moneda, BigDecimal ingresos, BigDecimal egresos,
                                 BigDecimal saldoNeto, BigDecimal efectivoEsperado,
                                 BigDecimal efectivoContado, BigDecimal diferencia) {}

    public record MovimientoDto(Long id, LocalDateTime fecha, String tipo, String origen,
                                String metodoPago, String moneda, BigDecimal monto,
                                String concepto, Integer idVenta, String registradoPor) {}

    public record CajaDto(Integer id, String estado, LocalDateTime fechaApertura, LocalDateTime fechaCierre,
                          String abiertaPor, String cerradaPor, String observacionesApertura,
                          String observacionesCierre, List<SaldoMonedaDto> saldos,
                          List<MovimientoDto> movimientos) {}
}
