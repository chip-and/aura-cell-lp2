package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.TipoEntrega;
import com.softwareventas.api.servicio.TipoEntregaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/tipo-entrega")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class TipoEntregaController {

    @Autowired
    private TipoEntregaService service;

    @GetMapping
    public ResponseEntity<List<TipoEntrega>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TipoEntrega> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<TipoEntrega> crear(@Valid @RequestBody TipoEntrega tipo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(tipo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoEntrega> actualizar(@PathVariable Integer id, @Valid @RequestBody TipoEntrega tipo) {
        return ResponseEntity.ok(service.actualizar(id, tipo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
