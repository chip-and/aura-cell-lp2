package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Comprobante;
import com.softwareventas.api.repositorio.ComprobanteRepository;
import com.softwareventas.api.repositorio.VentaRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/comprobantes")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
public class ComprobanteController {

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @GetMapping
    public ResponseEntity<List<Comprobante>> listar() {
        return ResponseEntity.ok(comprobanteRepository.findAll());
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<Comprobante>> listarPaginado(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(comprobanteRepository.findAll(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comprobante> obtener(@PathVariable Integer id) {
        return comprobanteRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<Comprobante>> obtenerPorCliente(@PathVariable Integer idCliente) {
        return ResponseEntity.ok(comprobanteRepository.findByIdcliente(idCliente));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Comprobante> crear(@Valid @RequestBody Comprobante comprobante) {
        if (comprobanteRepository.existsByIdserieAndNumero(comprobante.getIdserie(), comprobante.getNumero())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        comprobante.setEstado(true);
        comprobante.setFecha(new java.sql.Timestamp(System.currentTimeMillis()));
        return ResponseEntity.status(HttpStatus.CREATED).body(comprobanteRepository.save(comprobante));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Comprobante> actualizar(@PathVariable Integer id, @Valid @RequestBody Comprobante datos) {
        if (ventaRepository.existsByIdcomprobante(id)) return ResponseEntity.status(HttpStatus.CONFLICT).build();
        return comprobanteRepository.findById(id)
                .map(existente -> {
                    existente.setIdserie(datos.getIdserie());
                    existente.setNumero(datos.getNumero());
                    existente.setMoneda(datos.getMoneda());
                    existente.setIdtipoComprobantes(datos.getIdtipoComprobantes());
                    existente.setIdcliente(datos.getIdcliente());
                    existente.setIgv(datos.getIgv());
                    existente.setImporte(datos.getImporte());
                    existente.setEstado(datos.getEstado());
                    return ResponseEntity.ok(comprobanteRepository.save(existente));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (ventaRepository.existsByIdcomprobante(id)) return ResponseEntity.status(HttpStatus.CONFLICT).build();
        var optional = comprobanteRepository.findById(id);
        if (optional.isPresent()) {
            Comprobante c = optional.get();
            c.setEstado(false);
            comprobanteRepository.save(c);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
