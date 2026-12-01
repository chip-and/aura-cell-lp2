package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.servicio.CelularService;
import com.softwareventas.api.servicio.CelularImagenStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/celulares")
@Tag(name = "Celulares", description = "API para gestión de celulares")
public class CelularController {

    @Autowired
    private CelularService celularService;

    @Autowired
    private CelularImagenStorageService celularImagenStorageService;

    @GetMapping
    @Operation(summary = "Listar todos los celulares")
    public ResponseEntity<List<Celular>> listarTodos() {
        return ResponseEntity.ok(celularService.listarTodos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar todos los celulares paginados")
    public ResponseEntity<Page<Celular>> listarTodosPaginado(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(celularService.listarTodosPaginado(pageable));
    }

    @GetMapping("/activos")
    @Operation(summary = "Listar celulares activos")
    public ResponseEntity<List<Celular>> listarActivos() {
        return ResponseEntity.ok(celularService.listarActivos());
    }

    @GetMapping("/activos/paginado")
    @Operation(summary = "Listar celulares activos paginado")
    public ResponseEntity<Page<Celular>> listarActivosPaginado(
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(celularService.listarActivosPaginado(pageable));
    }

    @GetMapping("/destacados")
    @Operation(summary = "Listar celulares destacados")
    public ResponseEntity<List<Celular>> listarDestacados() {
        return ResponseEntity.ok(celularService.listarDestacados());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener celular por ID")
    public ResponseEntity<Celular> buscarPorId(@PathVariable Integer id) {
        Optional<Celular> celular = celularService.buscarPorId(id);
        return celular.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener celular por código")
    public ResponseEntity<Celular> buscarPorCodigo(@PathVariable String codigo) {
        Optional<Celular> celular = celularService.buscarPorCodigo(codigo);
        return celular.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/marca/{idMarca}")
    @Operation(summary = "Listar celulares por marca")
    public ResponseEntity<List<Celular>> buscarPorMarca(@PathVariable Integer idMarca) {
        return ResponseEntity.ok(celularService.buscarPorMarca(idMarca));
    }

    @GetMapping("/categoria/{idCategoria}")
    @Operation(summary = "Listar celulares por categoría")
    public ResponseEntity<List<Celular>> buscarPorCategoria(@PathVariable Integer idCategoria) {
        return ResponseEntity.ok(celularService.buscarPorCategoria(idCategoria));
    }

    @GetMapping("/marca/{idMarca}/categoria/{idCategoria}")
    @Operation(summary = "Listar celulares por marca y categoría")
    public ResponseEntity<List<Celular>> buscarPorMarcaYCategoria(
            @PathVariable Integer idMarca, @PathVariable Integer idCategoria) {
        return ResponseEntity.ok(celularService.buscarPorMarcaYCategoria(idMarca, idCategoria));
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar celulares por modelo")
    public ResponseEntity<List<Celular>> buscarPorModelo(@RequestParam String termino) {
        return ResponseEntity.ok(celularService.buscarPorModelo(termino));
    }

    @GetMapping("/buscar/completo")
    @Operation(summary = "Buscar celulares por modelo o descripción")
    public ResponseEntity<List<Celular>> buscarPorModeloODescripcion(@RequestParam String termino) {
        return ResponseEntity.ok(celularService.buscarPorModeloODescripcion(termino));
    }

    @GetMapping("/buscar/paginado")
    @Operation(summary = "Buscar celulares por modelo paginado")
    public ResponseEntity<Page<Celular>> buscarPorModeloPaginado(
            @RequestParam String termino,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(celularService.buscarPorModeloPaginado(termino, pageable));
    }

    @GetMapping("/precio")
    @Operation(summary = "Buscar celulares por rango de precio")
    public ResponseEntity<List<Celular>> buscarPorRangoPrecio(
            @RequestParam BigDecimal precioMin, @RequestParam BigDecimal precioMax) {
        return ResponseEntity.ok(celularService.buscarPorRangoPrecio(precioMin, precioMax));
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Listar celulares con stock bajo")
    public ResponseEntity<List<Celular>> listarStockBajo() {
        return ResponseEntity.ok(celularService.listarStockBajo());
    }

    @GetMapping("/agotados")
    @Operation(summary = "Listar celulares agotados")
    public ResponseEntity<List<Celular>> listarAgotados() {
        return ResponseEntity.ok(celularService.listarAgotados());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Crear nuevo celular")
    public ResponseEntity<Celular> crear(@Valid @RequestBody Celular celular) {
        if (celularService.existePorCodigo(celular.getCodigo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Celular nuevoCelular = celularService.guardar(celular);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCelular);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Actualizar celular")
    public ResponseEntity<Celular> actualizar(@PathVariable Integer id, @Valid @RequestBody Celular celular) {
        try {
            Celular celularActualizado = celularService.actualizar(id, celular);
            return ResponseEntity.ok(celularActualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Subir o reemplazar la imagen principal de un celular")
    public ResponseEntity<Celular> subirImagen(@PathVariable Integer id, @RequestParam("imagen") MultipartFile imagen) {
        celularService.buscarPorId(id)
                .orElseThrow(() -> new EntityNotFoundException("Celular no encontrado con id: " + id));
        String url = celularImagenStorageService.guardar(imagen);
        return ResponseEntity.ok(celularService.actualizarImagenPrincipal(id, url));
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Actualizar stock de un celular")
    public ResponseEntity<Celular> actualizarStock(@PathVariable Integer id, @RequestParam Integer stock) {
        try {
            Celular celular = celularService.actualizarStock(id, stock);
            return ResponseEntity.ok(celular);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/reducir-stock")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Reducir stock de un celular")
    public ResponseEntity<Celular> reducirStock(@PathVariable Integer id, @RequestParam Integer cantidad) {
        try {
            Celular celular = celularService.reducirStock(id, cantidad);
            return ResponseEntity.ok(celular);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}/aumentar-stock")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Aumentar stock de un celular")
    public ResponseEntity<Celular> aumentarStock(@PathVariable Integer id, @RequestParam Integer cantidad) {
        try {
            Celular celular = celularService.aumentarStock(id, cantidad);
            return ResponseEntity.ok(celular);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
    @Operation(summary = "Eliminar celular (lógico)")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        try {
            celularService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/fisico")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar celular físicamente")
    public ResponseEntity<Void> eliminarFisicamente(@PathVariable Integer id) {
        try {
            celularService.eliminarFisicamente(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
