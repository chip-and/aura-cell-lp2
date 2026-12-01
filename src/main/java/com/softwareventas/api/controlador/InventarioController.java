package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.UsuarioRepository;
import com.softwareventas.api.servicio.InventarioService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','ALMACEN')")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/movimientos")
    public ResponseEntity<Page<MovimientoInventario>> listarMovimientos(
            @PageableDefault(size = 20, sort = "fechaMovimiento") Pageable pageable) {
        return ResponseEntity.ok(inventarioService.listarMovimientos(pageable));
    }

    @GetMapping("/movimientos/producto/{idProducto}")
    public ResponseEntity<Page<MovimientoInventario>> movimientosPorProducto(
            @PathVariable Integer idProducto,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(inventarioService.buscarPorProducto(idProducto, pageable));
    }

    @GetMapping("/movimientos/fecha")
    public ResponseEntity<Page<MovimientoInventario>> movimientosPorFecha(
            @RequestParam String inicioStr,
            @RequestParam String finStr,
            @PageableDefault(size = 20) Pageable pageable) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime inicio = LocalDateTime.parse(inicioStr, formatter);
        LocalDateTime fin = LocalDateTime.parse(finStr, formatter);
        return ResponseEntity.ok(inventarioService.buscarPorFecha(inicio, fin, pageable));
    }

    @GetMapping("/kardex/producto/{idProducto}")
    public ResponseEntity<List<MovimientoInventario>> kardexProducto(
            @PathVariable Integer idProducto,
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin) {
        LocalDateTime fechaInicio = inicio != null ? LocalDateTime.parse(inicio, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : LocalDateTime.now().minusMonths(1);
        LocalDateTime fechaFin = fin != null ? LocalDateTime.parse(fin, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : LocalDateTime.now();
        return ResponseEntity.ok(inventarioService.obtenerKardex(idProducto, fechaInicio, fechaFin));
    }

    @GetMapping("/kardex/celular/{idCelular}")
    public ResponseEntity<List<MovimientoInventario>> kardexCelular(
            @PathVariable Integer idCelular,
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fin) {
        LocalDateTime fechaInicio = inicio != null ? LocalDateTime.parse(inicio, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : LocalDateTime.now().minusMonths(1);
        LocalDateTime fechaFin = fin != null ? LocalDateTime.parse(fin, DateTimeFormatter.ISO_LOCAL_DATE_TIME) : LocalDateTime.now();
        return ResponseEntity.ok(inventarioService.obtenerKardexCelular(idCelular, fechaInicio, fechaFin));
    }

    @PostMapping("/entrada")
    public ResponseEntity<?> registrarEntrada(
            @RequestParam Integer idProducto,
            @RequestParam Integer cantidad,
            @RequestParam BigDecimal precioUnitario,
            @RequestParam String origen,
            @RequestParam(required = false) Integer documentoRefId,
            @RequestParam(required = false) String observaciones) {
        try {
            return ResponseEntity.ok(inventarioService.registrarEntrada(idProducto, cantidad, precioUnitario, origen, documentoRefId, observaciones, usuarioActualId()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(java.util.Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/salida")
    public ResponseEntity<?> registrarSalida(
            @RequestParam Integer idProducto,
            @RequestParam Integer cantidad,
            @RequestParam BigDecimal precioUnitario,
            @RequestParam String origen,
            @RequestParam(required = false) Integer documentoRefId,
            @RequestParam(required = false) String observaciones) {
        try {
            return ResponseEntity.ok(inventarioService.registrarSalida(idProducto, cantidad, precioUnitario, origen, documentoRefId, observaciones, usuarioActualId()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(java.util.Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("error", e.getMessage()));
        }
    }

    private Integer usuarioActualId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) return null;
        return usuarioRepository.findByUsername(authentication.getName()).map(Usuario::getIdUsuario).orElse(null);
    }

    @GetMapping("/resumen")
    public ResponseEntity<Object> obtenerResumen() {
        return ResponseEntity.ok(inventarioService.obtenerResumenInventario());
    }

    @GetMapping("/stock-bajo/productos")
    public ResponseEntity<List<Producto>> productosStockBajo() {
        return ResponseEntity.ok(inventarioService.obtenerProductosStockBajo());
    }

    @GetMapping("/stock-bajo/celulares")
    public ResponseEntity<List<Celular>> celularesStockBajo() {
        return ResponseEntity.ok(inventarioService.obtenerCelularesStockBajo());
    }
}
