package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Marca;
import com.softwareventas.api.servicio.MarcaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/marcas")
@Tag(name = "Marcas", description = "API para gestión de marcas de celulares")
public class MarcaController {

    @Autowired
    private MarcaService marcaService;

    @GetMapping
    @Operation(summary = "Listar todas las marcas")
    public ResponseEntity<List<Marca>> listarTodos() {
        return ResponseEntity.ok(marcaService.listarTodos());
    }

    @GetMapping("/activas")
    @Operation(summary = "Listar marcas activas")
    public ResponseEntity<List<Marca>> listarActivas() {
        return ResponseEntity.ok(marcaService.listarActivas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener marca por ID")
    public ResponseEntity<Marca> buscarPorId(@PathVariable Integer id) {
        Optional<Marca> marca = marcaService.buscarPorId(id);
        return marca.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar marcas por nombre")
    public ResponseEntity<List<Marca>> buscarPorNombre(@RequestParam String nombre) {
        return ResponseEntity.ok(marcaService.buscarPorNombreParcial(nombre));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear nueva marca")
    public ResponseEntity<Marca> crear(@Valid @RequestBody Marca marca) {
        if (marcaService.existePorNombre(marca.getNombre())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Marca nuevaMarca = marcaService.guardar(marca);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaMarca);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar marca")
    public ResponseEntity<Marca> actualizar(@PathVariable Integer id, @Valid @RequestBody Marca marca) {
        try {
            Marca marcaActualizada = marcaService.actualizar(id, marca);
            return ResponseEntity.ok(marcaActualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar marca (lógico)")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            marcaService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/fisico")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar marca físicamente")
    public ResponseEntity<Void> eliminarFisicamente(@PathVariable Integer id) {
        try {
            marcaService.eliminarFisicamente(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
