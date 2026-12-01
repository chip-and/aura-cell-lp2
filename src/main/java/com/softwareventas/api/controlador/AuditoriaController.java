package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Auditoria;
import com.softwareventas.api.repositorio.AuditoriaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auditoria")
@PreAuthorize("hasRole('ADMIN')")
public class AuditoriaController {
    private final AuditoriaRepository repository;
    public AuditoriaController(AuditoriaRepository repository) { this.repository = repository; }
    @GetMapping public Page<Auditoria> listar(@PageableDefault(size = 50, sort = "fecha", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return repository.findAll(pageable);
    }
}
