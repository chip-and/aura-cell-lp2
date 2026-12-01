package com.softwareventas.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class TrabajadorDtos {
    private TrabajadorDtos() {}

    public record PersonaNuevaRequest(
        @NotNull Integer idtipoDocumento,
        @NotBlank @Size(max=100) @Pattern(regexp="^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message="El nombre solo admite letras, espacios, apóstrofos y guiones") String nombre,
        @NotBlank @Size(max=100) @Pattern(regexp="^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$", message="El apellido solo admite letras, espacios, apóstrofos y guiones") String apellido,
        @NotBlank @Size(min=6,max=20) @Pattern(regexp="[A-Za-z0-9.-]{6,20}", message="Usa entre 6 y 20 letras, números, puntos o guiones") String documentos,
        @Size(max=15) @Pattern(regexp="^(?:|[0-9]{7,15})$", message="Ingresa solo números, entre 7 y 15 dígitos") String telefono,
        @Email @Size(max=150) String email
    ) {}

    public record AltaCompletaRequest(
        @NotNull @Valid PersonaNuevaRequest persona,
        @NotBlank @Size(max=100) String cargo,
        @Size(max=100) String area,
        @NotNull @DecimalMin("0.00") BigDecimal sueldo,
        @NotNull LocalDate fechaContratacion,
        LocalDate fechaVigenciaSueldo
    ) {}

    public record NombreCatalogoRequest(@NotBlank @Size(max=100) String nombre) {}

    public record HistorialSueldoDto(Integer idHistorialSueldo, BigDecimal sueldo, LocalDate fechaVigencia,
                                     String motivo, String usuarioRegistra, java.time.LocalDateTime fechaRegistro) {}
}
