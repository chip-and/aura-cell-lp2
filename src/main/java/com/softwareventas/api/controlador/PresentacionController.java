package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Presentacion;
import com.softwareventas.api.servicio.PresentacionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/presentaciones")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class PresentacionController {

    @Autowired
    private PresentacionService service;

    @GetMapping
    public ResponseEntity<List<Presentacion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<Presentacion>> listarActivas() {
        return ResponseEntity.ok(service.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Presentacion> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Presentacion> crear(@Valid @RequestBody Presentacion presentacion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(presentacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Presentacion> actualizar(@PathVariable Integer id, @Valid @RequestBody Presentacion presentacion) {
        return ResponseEntity.ok(service.actualizar(id, presentacion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            service.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
