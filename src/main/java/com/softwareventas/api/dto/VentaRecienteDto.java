package com.softwareventas.api.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

public record VentaRecienteDto(
        Integer idcomprobante,
        Integer idcliente,
        String nombreCliente,
        BigDecimal total,
        Timestamp fecha) {
}
