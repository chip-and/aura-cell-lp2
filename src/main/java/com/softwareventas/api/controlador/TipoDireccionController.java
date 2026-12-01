package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.TipoDireccion;
import com.softwareventas.api.servicio.TipoDireccionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/tipo-direccion")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class TipoDireccionController {

    @Autowired
    private TipoDireccionService service;

    @GetMapping
    public ResponseEntity<List<TipoDireccion>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoDireccion> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<TipoDireccion> crear(@Valid @RequestBody TipoDireccion tipo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(tipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoDireccion> actualizar(@PathVariable Integer id, @Valid @RequestBody TipoDireccion tipo) {
        return ResponseEntity.ok(service.actualizar(id, tipo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
