package com.softwareventas.api.servicio;

import java.util.Optional;

public final class WhatsappPhoneNumber {
    private WhatsappPhoneNumber() {}

    public static Optional<String> normalizar(String telefono, String codigoPais) {
        if (telefono == null || telefono.isBlank()) return Optional.empty();
        String digits = telefono.replaceAll("\\D", "");
        if (digits.startsWith("00")) digits = digits.substring(2);
        if (digits.length() == 9 && digits.startsWith("9") && codigoPais != null && !codigoPais.isBlank()) {
            digits = codigoPais.replaceAll("\\D", "") + digits;
        }
        if (digits.length() < 8 || digits.length() > 15) return Optional.empty();
        return Optional.of(digits);
    }
}
