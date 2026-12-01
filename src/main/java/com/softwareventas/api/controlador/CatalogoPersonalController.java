package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.TrabajadorDtos;
import com.softwareventas.api.modelo.AreaTrabajador;
import com.softwareventas.api.modelo.CargoTrabajador;
import com.softwareventas.api.repositorio.AreaTrabajadorRepository;
import com.softwareventas.api.repositorio.CargoTrabajadorRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/catalogos-personal")
@PreAuthorize("hasRole('ADMIN')")
public class CatalogoPersonalController {
    private final CargoTrabajadorRepository cargos;
    private final AreaTrabajadorRepository areas;

    public CatalogoPersonalController(CargoTrabajadorRepository cargos, AreaTrabajadorRepository areas) {
        this.cargos = cargos;
        this.areas = areas;
    }

    @GetMapping("/cargos") public ResponseEntity<?> listarCargos() { return ResponseEntity.ok(cargos.findByActivoTrueOrderByNombreAsc()); }
    @GetMapping("/areas") public ResponseEntity<?> listarAreas() { return ResponseEntity.ok(areas.findByActivoTrueOrderByNombreAsc()); }

    @PostMapping("/cargos")
    public ResponseEntity<?> crearCargo(@Valid @RequestBody TrabajadorDtos.NombreCatalogoRequest request) {
        String nombre = request.nombre().trim();
        if (cargos.existsByNombreIgnoreCase(nombre)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Ese cargo ya existe en el catálogo."));
        CargoTrabajador cargo = new CargoTrabajador(); cargo.setNombre(nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(cargos.save(cargo));
    }

    @PostMapping("/areas")
    public ResponseEntity<?> crearArea(@Valid @RequestBody TrabajadorDtos.NombreCatalogoRequest request) {
        String nombre = request.nombre().trim();
        if (areas.existsByNombreIgnoreCase(nombre)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Esa área ya existe en el catálogo."));
        AreaTrabajador area = new AreaTrabajador(); area.setNombre(nombre);
        return ResponseEntity.status(HttpStatus.CREATED).body(areas.save(area));
    }
}
