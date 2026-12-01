package com.softwareventas.api.servicio;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class CalculoImportesVenta {

    private static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    private CalculoImportesVenta() {}

    static BigDecimal subtotal(int cantidad, BigDecimal precioUnitario) {
        return precioUnitario.setScale(2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal igv(BigDecimal subtotal) {
        return subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal total(BigDecimal subtotal, BigDecimal igv) {
        return subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);
    }
}
