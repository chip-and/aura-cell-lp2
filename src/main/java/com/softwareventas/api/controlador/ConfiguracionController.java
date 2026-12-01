package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Configuracion;
import com.softwareventas.api.servicio.ConfiguracionService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/configuracion")
@CrossOrigin(origins = "*")
@PreAuthorize("hasRole('ADMIN')")
public class ConfiguracionController {

    @Autowired
    private ConfiguracionService configuracionService;

    @GetMapping
    public ResponseEntity<List<Configuracion>> listar() {
        return ResponseEntity.ok(configuracionService.listar());
    }

    @GetMapping("/{clave}")
    public ResponseEntity<Configuracion> obtener(@PathVariable String clave) {
        try {
            return ResponseEntity.ok(configuracionService.obtenerPorClave(clave));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/valor/{clave}")
    public ResponseEntity<String> obtenerValor(@PathVariable String clave) {
        try {
            return ResponseEntity.ok(configuracionService.obtenerValor(clave));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<Configuracion> crear(@Valid @RequestBody Configuracion config) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(configuracionService.crear(config));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{clave}")
    public ResponseEntity<Configuracion> actualizar(@PathVariable String clave, @RequestBody Map<String, String> body) {
        try {
            if (body == null) return ResponseEntity.badRequest().build();
            String nuevoValor = body.get("valor");
            return ResponseEntity.ok(configuracionService.actualizar(clave, nuevoValor));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @DeleteMapping("/{clave}")
    public ResponseEntity<Void> eliminar(@PathVariable String clave) {
        try {
            configuracionService.eliminar(clave);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
