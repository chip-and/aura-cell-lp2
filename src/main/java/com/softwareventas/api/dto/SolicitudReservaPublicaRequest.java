package com.softwareventas.api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SolicitudReservaPublicaRequest(
        @NotBlank @Size(min = 2, max = 120)
        @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M} .'-]{0,119}$",
                message = "El nombre solo puede contener letras, espacios, apóstrofos y guiones.") String nombre,
        @NotBlank @Pattern(regexp = "^[0-9]{7,15}$",
                message = "Ingresa solo números, entre 7 y 15 dígitos.") String telefono,
        @Email @Size(max = 150) String email,
        @NotNull @Positive Integer idCelular,
        @NotNull @Min(1) @Max(5) Integer cantidad,
        @Size(max = 500) String comentario,
        @AssertTrue boolean aceptaContacto,
        @Size(max = 200) String sitioWeb
) {}
