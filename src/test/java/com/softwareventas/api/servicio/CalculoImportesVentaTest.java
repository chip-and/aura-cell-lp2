package com.softwareventas.api.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculoImportesVentaTest {

    @Test
    void calculaSubtotalEImpuestoConDosDecimales() {
        BigDecimal subtotal = CalculoImportesVenta.subtotal(3, new BigDecimal("0.10"));
        BigDecimal igv = CalculoImportesVenta.igv(subtotal);

        assertEquals(new BigDecimal("0.30"), subtotal);
        assertEquals(new BigDecimal("0.05"), igv);
        assertEquals(new BigDecimal("0.35"), CalculoImportesVenta.total(subtotal, igv));
    }

    @Test
    void redondeaElImpuestoAlCentimoMasCercano() {
        BigDecimal subtotal = new BigDecimal("0.05");

        assertEquals(new BigDecimal("0.01"), CalculoImportesVenta.igv(subtotal));
    }
}
