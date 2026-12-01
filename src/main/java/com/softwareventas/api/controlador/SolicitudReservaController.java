package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.SolicitudReserva;
import com.softwareventas.api.dto.ConfirmarPagoReservaRequest;
import com.softwareventas.api.dto.SolicitudPagoRequest;
import com.softwareventas.api.servicio.SolicitudReservaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.security.Principal;

@RestController
@RequestMapping("/api/solicitudes-reserva")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
public class SolicitudReservaController {

    private final SolicitudReservaService solicitudReservaService;

    public SolicitudReservaController(SolicitudReservaService solicitudReservaService) {
        this.solicitudReservaService = solicitudReservaService;
    }

    @GetMapping
    public ResponseEntity<List<SolicitudReservaService.SolicitudResponse>> listar() {
        return ResponseEntity.ok(solicitudReservaService.listarSolicitudes());
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id,
                                              @RequestParam SolicitudReserva.Estado estado) {
        try {
            return ResponseEntity.ok(solicitudReservaService.actualizarEstado(id, estado));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/solicitar-pago")
    public ResponseEntity<?> solicitarPago(@PathVariable Integer id,
                                           @Valid @RequestBody SolicitudPagoRequest request) {
        try {
            return ResponseEntity.ok(solicitudReservaService.solicitarPago(id, request));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/confirmar-pago")
    public ResponseEntity<?> confirmarPago(@PathVariable Integer id,
                                           @Valid @RequestBody ConfirmarPagoReservaRequest request,
                                           Principal principal) {
        try {
            return ResponseEntity.ok(solicitudReservaService.confirmarPago(id, request, principal.getName()));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }
}
