package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.Vistaproductos;
import com.softwareventas.api.servicio.ProductoService;
import com.softwareventas.api.servicio.VistaProductoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoControlador {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private VistaProductoService vistaProductoService;

    // LISTAR PRODUCTOS (Vista) - Para frontend de ventas
    @GetMapping("/vista")
    public ResponseEntity<List<Vistaproductos>> listarVista() {
        return ResponseEntity.ok(vistaProductoService.listar());
    }

    // LISTAR TODOS (Tabla completa)
    @GetMapping
    public ResponseEntity<List<Producto>> listarTodos() {
        return ResponseEntity.ok(productoService.listarTodos());
    }

    // LISTAR ACTIVOS
    @GetMapping("/activos")
    public ResponseEntity<List<Producto>> listarActivos() {
        return ResponseEntity.ok(productoService.listarActivos());
    }

    // BUSCAR POR TÉRMINO
    @GetMapping("/buscar")
    public ResponseEntity<List<Producto>> buscar(@RequestParam String termino) {
        return ResponseEntity.ok(productoService.buscarPorTermino(termino));
    }

    // STOCK BAJO
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<Producto>> stockBajo() {
        return ResponseEntity.ok(productoService.listarStockBajo());
    }

    // AGOTADOS
    @GetMapping("/agotados")
    public ResponseEntity<List<Producto>> agotados() {
        return ResponseEntity.ok(productoService.listarAgotados());
    }

    // OBTENER POR ID
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable Integer id) {
        try {
            return ResponseEntity.ok(productoService.obtenerPorId(id));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // CREAR
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        try {
            Producto creado = productoService.crear(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // ACTUALIZAR
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public ResponseEntity<Producto> actualizar(@PathVariable Integer id, @Valid @RequestBody Producto producto) {
        try {
            return ResponseEntity.ok(productoService.actualizar(id, producto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // DESCONTAR STOCK
    @PatchMapping("/{id}/descontar-stock")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public ResponseEntity<Void> descontarStock(@PathVariable Integer id, @RequestParam Integer cantidad) {
        try {
            productoService.descontarStock(id, cantidad);
            return ResponseEntity.ok().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // ELIMINAR
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            productoService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
