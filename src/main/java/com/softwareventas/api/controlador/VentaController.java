package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.VentaRequest;
import com.softwareventas.api.dto.DevolucionRequest;
import com.softwareventas.api.modelo.Devolucion;
import com.softwareventas.api.modelo.DetalleVenta;
import com.softwareventas.api.modelo.DetalleDevolucion;
import com.softwareventas.api.modelo.Venta;
import com.softwareventas.api.servicio.VentaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
public class VentaController {

    private static final Logger log = LoggerFactory.getLogger(VentaController.class);

    @Autowired
    private VentaService ventaService;

    @GetMapping
    public ResponseEntity<List<Venta>> listar() {
        return ResponseEntity.ok(ventaService.listarVentas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venta> obtener(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(ventaService.obtenerPorId(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Venta>> obtenerPorCliente(@PathVariable Integer idCliente) {
        return ResponseEntity.ok(ventaService.obtenerPorCliente(idCliente));
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody VentaRequest request) {
        try {
            Venta venta = ventaService.guardarVenta(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(venta);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
        } catch (RuntimeException e) {
            log.error("Error interno al registrar la venta", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("mensaje", "No se pudo registrar la venta por un error interno."));
        }
    }

    @PutMapping("/{id}/anular")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> anular(@PathVariable Integer id) {
        try {
            ventaService.anularVenta(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/detalles")
    public ResponseEntity<List<DetalleVenta>> detalles(@PathVariable Integer id) {
        try { return ResponseEntity.ok(ventaService.listarDetalles(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }

    @GetMapping("/{id}/devoluciones")
    public ResponseEntity<List<Devolucion>> devoluciones(@PathVariable Integer id) {
        try { return ResponseEntity.ok(ventaService.listarDevoluciones(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }

    @GetMapping("/{id}/devoluciones/detalles")
    public ResponseEntity<List<DetalleDevolucion>> detallesDevoluciones(@PathVariable Integer id) {
        try { return ResponseEntity.ok(ventaService.listarDetallesDevolucion(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }

    @PostMapping("/{id}/devoluciones")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> devolver(@PathVariable Integer id, @Valid @RequestBody DevolucionRequest request) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarDevolucion(id, request)); }
        catch (EntityNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("mensaje", e.getMessage())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage())); }
    }
}
