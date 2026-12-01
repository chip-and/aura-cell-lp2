package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.TrabajadorDtos;
import com.softwareventas.api.modelo.Trabajador;
import com.softwareventas.api.servicio.TrabajadorService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trabajadores")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class TrabajadorController {

    private final TrabajadorService trabajadorService;

    public TrabajadorController(TrabajadorService trabajadorService) {
        this.trabajadorService = trabajadorService;
    }

    @GetMapping
    public ResponseEntity<List<Trabajador>> listar() {
        return ResponseEntity.ok(trabajadorService.listar());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<Trabajador>> listarActivos() {
        return ResponseEntity.ok(trabajadorService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trabajador> obtener(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(trabajadorService.obtener(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/historial-sueldos")
    public ResponseEntity<?> historialSueldos(@PathVariable Integer id) {
        try { return ResponseEntity.ok(trabajadorService.historialSueldos(id)); }
        catch (EntityNotFoundException e) { return ResponseEntity.notFound().build(); }
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Trabajador trabajador, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(trabajadorService.crear(trabajador, auth.getName()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorRespuesta(e.getMessage()));
        }
    }

    @PostMapping("/con-persona")
    public ResponseEntity<?> crearConPersona(@Valid @RequestBody TrabajadorDtos.AltaCompletaRequest request, Authentication auth) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(trabajadorService.crearConPersona(request, auth.getName()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorRespuesta(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Integer id, @Valid @RequestBody Trabajador trabajador, Authentication auth) {
        try {
            return ResponseEntity.ok(trabajadorService.actualizar(id, trabajador, auth.getName()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorRespuesta(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        try {
            trabajadorService.desactivar(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private record ErrorRespuesta(String mensaje) {}
}
