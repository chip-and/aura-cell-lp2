package com.softwareventas.api.dto;

import com.softwareventas.api.modelo.PagoPlanilla;
import com.softwareventas.api.modelo.ConceptoDetallePlanilla;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PlanillaDtos {
    private PlanillaDtos() {}

    public record CrearPlanillaRequest(
        @NotNull @Min(2000) @Max(2200) Integer anio,
        @NotNull @Min(1) @Max(12) Integer mes,
        @Size(max = 500) String observaciones
    ) {}

    public record ActualizarDetalleRequest(
        @NotNull @DecimalMin("0.00") BigDecimal bonificaciones,
        @NotNull @DecimalMin("0.00") BigDecimal descuentos,
        @Size(max = 500) String observaciones
    ) {}

    public record ConceptoRequest(
        @NotNull ConceptoDetallePlanilla.Tipo tipo,
        @NotNull @Size(min = 2, max = 120) String descripcion,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monto
    ) {}

    public record ActualizarConceptosRequest(
        @NotNull List<@Valid ConceptoRequest> conceptos,
        @Size(max = 500) String observaciones
    ) {}

    public record RegistrarPagoRequest(
        @NotNull Integer idDetallePlanilla,
        @NotNull @DecimalMin(value = "0.01") BigDecimal monto,
        PagoPlanilla.Metodo metodoPago,
        LocalDateTime fechaPago,
        @Size(max = 100) String referencia,
        @Size(max = 250) String observaciones
    ) {}

    public record PagoDto(Integer idPagoPlanilla, LocalDateTime fechaPago, BigDecimal monto,
                          String metodoPago, String referencia, String observaciones, String registradoPor) {}

    public record ConceptoDto(Integer id, String tipo, String descripcion, BigDecimal monto) {}

    public record DetalleDto(Integer idDetallePlanilla, Integer idTrabajador, String nombreTrabajador,
                             String documentoTrabajador, String cargo, BigDecimal sueldoBase,
                             BigDecimal bonificaciones, BigDecimal descuentos, BigDecimal netoPagar,
                             BigDecimal montoPagado, BigDecimal saldoPendiente, String observaciones,
                             List<PagoDto> pagos, List<ConceptoDto> conceptos) {}

    public record PlanillaDto(Integer idPlanilla, Integer periodoAnio, Integer periodoMes, String estado,
                              BigDecimal totalSueldoBase, BigDecimal totalBonificaciones,
                              BigDecimal totalDescuentos, BigDecimal totalNeto, BigDecimal totalPagado,
                              BigDecimal saldoPendiente, Integer cantidadTrabajadores, String observaciones,
                              LocalDateTime fechaCreacion, LocalDateTime fechaAprobacion,
                              LocalDateTime fechaPagoCompleto, String creadoPor, String aprobadoPor,
                              List<DetalleDto> detalles) {}
}
