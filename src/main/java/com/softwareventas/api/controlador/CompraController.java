package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Compra;
import com.softwareventas.api.servicio.CompraService;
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
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class CompraController {
    private final CompraService service;
    public CompraController(CompraService service) { this.service = service; }
    @GetMapping public List<Compra> listar() { return service.listar(); }
    @GetMapping("/{id}") public ResponseEntity<?> obtener(@PathVariable Integer id) {
        try { return ResponseEntity.ok(service.obtener(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }
    @PostMapping public ResponseEntity<?> crear(@Valid @RequestBody CrearCompraRequest request) {
        try {
            Compra compra = service.crear(request.idProveedor(), request.observaciones(), request.items().stream()
                    .map(item -> new CompraService.ItemInput(item.idProducto(), item.cantidad(), item.precioUnitario())).toList());
            return ResponseEntity.status(HttpStatus.CREATED).body(compra);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @PutMapping("/{id}/anular") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<?> anular(@PathVariable Integer id) {
        try { service.anular(id); return ResponseEntity.noContent().build(); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalStateException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); }
    }
    public record CrearCompraRequest(@NotNull @Positive Integer idProveedor,
            @Size(max = 500) String observaciones, @NotEmpty @Valid List<DetalleRequest> items) {}
    public record DetalleRequest(@NotNull @Positive Integer idProducto, @NotNull @Positive Integer cantidad,
            @NotNull @DecimalMin(value = "0.01") BigDecimal precioUnitario) {}
}
