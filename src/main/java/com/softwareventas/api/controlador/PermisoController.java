package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Permiso;
import com.softwareventas.api.servicio.PermisoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/permisos")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class PermisoController {

    @Autowired
    private PermisoService permisoService;

    @GetMapping
    public ResponseEntity<List<Permiso>> listar() {
        return ResponseEntity.ok(permisoService.listar());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<Permiso>> listarActivos() {
        return ResponseEntity.ok(permisoService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Permiso> obtener(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(permisoService.obtenerPorId(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Permiso> crear(@Valid @RequestBody Permiso permiso) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(permisoService.crear(permiso));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Permiso> actualizar(@PathVariable Integer id, @Valid @RequestBody Permiso permiso) {
        try {
            return ResponseEntity.ok(permisoService.actualizar(id, permiso));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            permisoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
