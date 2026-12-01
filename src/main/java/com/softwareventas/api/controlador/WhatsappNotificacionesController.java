package com.softwareventas.api.controlador;

import com.softwareventas.api.servicio.AdministracionWhatsappService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/whatsapp-notificaciones")
public class WhatsappNotificacionesController {
    private final AdministracionWhatsappService administracionService;

    public WhatsappNotificacionesController(AdministracionWhatsappService administracionService) {
        this.administracionService = administracionService;
    }

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdministracionWhatsappService.PanelResponse> obtenerPanel() {
        return ResponseEntity.ok(administracionService.obtenerPanel());
    }

    @PutMapping("/{idTrabajador}")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizar(@PathVariable Integer idTrabajador,
                                        @RequestBody AdministracionWhatsappService.CambioWhatsappRequest request,
                                        Authentication authentication) {
        try {
            return ResponseEntity.ok(administracionService.actualizar(idTrabajador, request, authentication.getName()));
        } catch (EntityNotFoundException error) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException error) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(error.getMessage()));
        }
    }

    @GetMapping("/mi-cuenta")
    public ResponseEntity<AdministracionWhatsappService.MiCuentaWhatsapp> obtenerMiCuenta(Authentication authentication) {
        return ResponseEntity.ok(administracionService.obtenerMiCuenta(authentication.getName()));
    }

    @PutMapping("/mi-cuenta")
    public ResponseEntity<?> actualizarMiCuenta(@RequestBody AdministracionWhatsappService.MiCuentaWhatsappRequest request,
                                                Authentication authentication) {
        try {
            return ResponseEntity.ok(administracionService.actualizarMiCuenta(authentication.getName(), request));
        } catch (EntityNotFoundException error) {
            return ResponseEntity.notFound().build();
        } catch (IllegalArgumentException error) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(error.getMessage()));
        }
    }

    private record ErrorResponse(String mensaje) {}
}
