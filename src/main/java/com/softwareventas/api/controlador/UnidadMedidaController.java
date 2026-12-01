package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.UnidadMedida;
import com.softwareventas.api.servicio.UnidadMedidaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/unidades-medida")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class UnidadMedidaController {

    @Autowired
    private UnidadMedidaService service;

    @GetMapping
    public ResponseEntity<List<UnidadMedida>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/activas")
    public ResponseEntity<List<UnidadMedida>> listarActivas() {
        return ResponseEntity.ok(service.listarActivas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UnidadMedida> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<UnidadMedida> crear(@Valid @RequestBody UnidadMedida unidad) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(unidad));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UnidadMedida> actualizar(@PathVariable Integer id, @Valid @RequestBody UnidadMedida unidad) {
        return ResponseEntity.ok(service.actualizar(id, unidad));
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
