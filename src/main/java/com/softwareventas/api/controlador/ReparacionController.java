package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.ReparacionDtos;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.servicio.ReparacionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reparaciones")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR','TECNICO')")
public class ReparacionController {
    private final ReparacionService reparacionService;

    public ReparacionController(ReparacionService reparacionService) {
        this.reparacionService = reparacionService;
    }

    @GetMapping("/catalogos")
    public ReparacionDtos.Catalogos catalogos(@AuthenticationPrincipal Usuario usuario) {
        return reparacionService.catalogos(usuario);
    }

    @GetMapping("/clientes")
    public List<ReparacionDtos.ClienteOpcion> buscarClientes(@RequestParam(defaultValue = "") String termino) {
        return reparacionService.buscarClientes(termino);
    }

    @GetMapping
    public List<ReparacionDtos.Fila> listar(@AuthenticationPrincipal Usuario usuario) {
        return reparacionService.listar(usuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id, @AuthenticationPrincipal Usuario usuario) {
        try {
            return ResponseEntity.ok(reparacionService.obtener(id, usuario));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public ResponseEntity<?> crear(@Valid @RequestBody ReparacionDtos.CrearRequest request,
                                   @AuthenticationPrincipal Usuario usuario) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(reparacionService.crear(request, usuario));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/avance")
    @PreAuthorize("hasAnyRole('ADMIN','TECNICO')")
    public ResponseEntity<?> actualizarAvance(@PathVariable Long id,
                                              @Valid @RequestBody ReparacionDtos.AvanceRequest request,
                                              @AuthenticationPrincipal Usuario usuario) {
        try {
            return ResponseEntity.ok(reparacionService.actualizarAvance(id, request, usuario));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/asignacion")
    @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
    public ResponseEntity<?> asignar(@PathVariable Long id, @Valid @RequestBody ReparacionDtos.AsignarRequest request,
                                     @AuthenticationPrincipal Usuario usuario) {
        try {
            return ResponseEntity.ok(reparacionService.asignarTecnico(id, request.getIdTecnico(), usuario));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
