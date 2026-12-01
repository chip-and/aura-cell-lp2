package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.PlanillaDtos;
import com.softwareventas.api.servicio.PlanillaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/planillas")
@PreAuthorize("hasRole('ADMIN')")
public class PlanillaController {
    private final PlanillaService service;
    public PlanillaController(PlanillaService service) { this.service = service; }

    @GetMapping public List<PlanillaDtos.PlanillaDto> listar() { return service.listar(); }
    @GetMapping("/{id}") public ResponseEntity<?> obtener(@PathVariable Integer id) {
        try { return ResponseEntity.ok(service.obtener(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }
    @PostMapping public ResponseEntity<?> crear(@Valid @RequestBody PlanillaDtos.CrearPlanillaRequest request, Authentication auth) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request, auth.getName())); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); }
        catch (EntityNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}/detalles/{detalleId}")
    public ResponseEntity<?> actualizarDetalle(@PathVariable Integer id, @PathVariable Integer detalleId,
                                               @Valid @RequestBody PlanillaDtos.ActualizarDetalleRequest request) {
        try { return ResponseEntity.ok(service.actualizarDetalle(id, detalleId, request)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}/detalles/{detalleId}/conceptos")
    public ResponseEntity<?> actualizarConceptos(@PathVariable Integer id, @PathVariable Integer detalleId,
                                                  @Valid @RequestBody PlanillaDtos.ActualizarConceptosRequest request) {
        try { return ResponseEntity.ok(service.actualizarConceptos(id, detalleId, request)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/{id}/aprobar")
    public ResponseEntity<?> aprobar(@PathVariable Integer id, Authentication auth) {
        try { return ResponseEntity.ok(service.aprobar(id, auth.getName())); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/{id}/pagos")
    public ResponseEntity<?> pago(@PathVariable Integer id, @Valid @RequestBody PlanillaDtos.RegistrarPagoRequest request, Authentication auth) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarPago(id, request, auth.getName())); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
