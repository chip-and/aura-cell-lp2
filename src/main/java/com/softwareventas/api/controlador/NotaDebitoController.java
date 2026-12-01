package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.NotaDebito;
import com.softwareventas.api.servicio.NotaDebitoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notas-debito")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class NotaDebitoController {
    private final NotaDebitoService service;

    public NotaDebitoController(NotaDebitoService service) { this.service = service; }

    @GetMapping
    public List<NotaDebito> listar() { return service.listar(); }

    @GetMapping("/comprobante/{id}")
    public List<NotaDebito> porComprobante(@PathVariable Integer id) { return service.listarPorComprobante(id); }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody CrearNotaRequest request) {
        try {
            NotaDebito creada = service.crear(request.serie(), request.numero(), request.idComprobanteOrigen(),
                    request.motivo(), request.moneda(), request.detalles().stream()
                    .map(item -> new NotaDebitoService.DetalleInput(item.descripcion(), item.cantidad(), item.precioUnitario()))
                    .toList());
            return ResponseEntity.status(HttpStatus.CREATED).body(creada);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/anular")
    public ResponseEntity<?> anular(@PathVariable Integer id) {
        try {
            service.anular(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    public record CrearNotaRequest(
            @NotBlank @Size(max = 4) String serie,
            @NotBlank @Pattern(regexp = "[0-9]{1,8}") String numero,
            @NotNull @Positive Integer idComprobanteOrigen,
            @NotBlank @Size(max = 250) String motivo,
            @NotBlank @Size(max = 10) String moneda,
            @NotEmpty @Valid List<DetalleRequest> detalles) {}

    public record DetalleRequest(
            @NotBlank @Size(max = 250) String descripcion,
            @NotNull @Positive Integer cantidad,
            @NotNull @DecimalMin(value = "0.01") BigDecimal precioUnitario) {}
}
