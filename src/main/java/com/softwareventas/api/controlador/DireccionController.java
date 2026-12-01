package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Direccion;
import com.softwareventas.api.servicio.DireccionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/direcciones")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class DireccionController {

    @Autowired
    private DireccionService service;

    @GetMapping
    public ResponseEntity<List<Direccion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Direccion>> listarPorCliente(@PathVariable Integer idCliente) {
        return ResponseEntity.ok(service.listarPorCliente(idCliente));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Direccion> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Direccion> crear(@Valid @RequestBody Direccion direccion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(direccion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Direccion> actualizar(@PathVariable Integer id, @Valid @RequestBody Direccion direccion) {
        return ResponseEntity.ok(service.actualizar(id, direccion));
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
