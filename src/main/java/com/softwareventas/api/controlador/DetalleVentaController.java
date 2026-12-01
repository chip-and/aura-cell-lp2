package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.DetalleVenta;
import com.softwareventas.api.repositorio.DetalleVentaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/detalle-ventas")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class DetalleVentaController {

    @Autowired
    private DetalleVentaRepository detalleRepository;

    @GetMapping
    public ResponseEntity<List<DetalleVenta>> listar() {
        return ResponseEntity.ok(detalleRepository.findAll());
    }

    @GetMapping("/comprobante/{idComprobante}")
    public ResponseEntity<List<DetalleVenta>> obtenerPorComprobante(@PathVariable Integer idComprobante) {
        return ResponseEntity.ok(detalleRepository.findByIdcomprobante(idComprobante));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DetalleVenta> obtener(@PathVariable Integer id) {
        return detalleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DetalleVenta> crear(@Valid @RequestBody DetalleVenta detalle) {
        return ResponseEntity.status(HttpStatus.CREATED).body(detalleRepository.save(detalle));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetalleVenta> actualizar(@PathVariable Integer id, @Valid @RequestBody DetalleVenta datos) {
        return detalleRepository.findById(id)
                .map(existente -> {
                    existente.setIdcomprobante(datos.getIdcomprobante());
                    existente.setIdproducto(datos.getIdproducto());
                    existente.setCantidad(datos.getCantidad());
                    existente.setPrecioUnitario(datos.getPrecioUnitario());
                    existente.setSubtotal(datos.getSubtotal());
                    return ResponseEntity.ok(detalleRepository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        var optional = detalleRepository.findById(id);
        if (optional.isPresent()) {
            detalleRepository.delete(optional.get());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
