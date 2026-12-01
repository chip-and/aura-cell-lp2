package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.CajaDtos;
import com.softwareventas.api.servicio.CajaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/caja")
public class CajaController {
    private final CajaService service;
    public CajaController(CajaService service) { this.service = service; }

    @GetMapping("/actual")
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public ResponseEntity<CajaDtos.CajaDto> actual() {
        CajaDtos.CajaDto abierta = service.obtenerAbierta();
        return abierta == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(abierta);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<CajaDtos.CajaDto> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> obtener(@PathVariable Integer id) {
        try { return ResponseEntity.ok(service.obtener(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }

    @PostMapping("/aperturas")
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public ResponseEntity<?> abrir(@Valid @RequestBody CajaDtos.AperturaRequest request, Authentication auth) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.abrir(request, auth.getName())); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage())); }
        catch (DataIntegrityViolationException e) { return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Otra persona abrió la caja al mismo tiempo. Actualiza la pantalla.")); }
        catch (EntityNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); }
    }

    @PostMapping("/movimientos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> movimiento(@Valid @RequestBody CajaDtos.MovimientoRequest request, Authentication auth) {
        try { return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarMovimiento(request, auth.getName())); }
        catch (EntityNotFoundException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @PostMapping("/cierre")
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public ResponseEntity<?> cerrar(@Valid @RequestBody CajaDtos.CierreRequest request, Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        try { return ResponseEntity.ok(service.cerrar(request, auth.getName(), admin)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
        catch (SecurityException e) { return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
