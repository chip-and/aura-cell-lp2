package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Proveedor;
import com.softwareventas.api.servicio.PadronRucService;
import com.softwareventas.api.servicio.ProveedorService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/proveedores")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class ProveedorController {
    private final ProveedorService service;
    private final PadronRucService padronRucService;
    public ProveedorController(ProveedorService service, PadronRucService padronRucService) {
        this.service = service;
        this.padronRucService = padronRucService;
    }
    @GetMapping public List<Proveedor> listar() { return service.listar(); }
    @GetMapping("/padron-ruc/{ruc}")
    public ResponseEntity<?> consultarPadronRuc(@PathVariable String ruc) {
        try {
            PadronRucService.ConsultaRuc resultado = padronRucService.buscar(ruc);
            return resultado == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(resultado);
        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
        }
    }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<?> crear(@Valid @RequestBody Proveedor proveedor) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(proveedor)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody Proveedor proveedor) {
        try { return ResponseEntity.ok(service.actualizar(id, proveedor)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        try { service.desactivar(id); return ResponseEntity.noContent().build(); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }
}
