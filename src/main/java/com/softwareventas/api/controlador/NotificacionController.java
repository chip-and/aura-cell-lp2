package com.softwareventas.api.controlador;

import com.softwareventas.api.servicio.NotificacionService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @GetMapping
    public ResponseEntity<NotificacionService.BandejaResponse> listar(Principal principal) {
        return ResponseEntity.ok(notificacionService.listar(principal.getName()));
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<?> marcarLeida(Principal principal, @PathVariable Integer id) {
        try {
            notificacionService.marcarLeida(principal.getName(), id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/leidas")
    public ResponseEntity<Map<String, String>> marcarTodasLeidas(Principal principal) {
        notificacionService.marcarTodasLeidas(principal.getName());
        return ResponseEntity.ok(Map.of("mensaje", "Notificaciones marcadas como leídas."));
    }
}
