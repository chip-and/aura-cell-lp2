package com.softwareventas.api.controlador;

import com.softwareventas.api.dto.SolicitudReservaPublicaRequest;
import com.softwareventas.api.dto.ReportarPagoReservaRequest;
import com.softwareventas.api.servicio.SolicitudReservaService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/publico")
public class SolicitudReservaPublicaController {

    private final SolicitudReservaService solicitudReservaService;

    public SolicitudReservaPublicaController(SolicitudReservaService solicitudReservaService) {
        this.solicitudReservaService = solicitudReservaService;
    }

    @GetMapping("/celulares")
    public ResponseEntity<List<SolicitudReservaService.ProductoPublico>> listarCatalogo() {
        return ResponseEntity.ok(solicitudReservaService.listarCatalogoPublico());
    }

    @PostMapping("/solicitudes-reserva")
    public ResponseEntity<?> crear(@Valid @RequestBody SolicitudReservaPublicaRequest request) {
        try {
            SolicitudReservaService.SolicitudRecibida respuesta = solicitudReservaService.crear(request);
            HttpStatus estado = respuesta.codigoSolicitud() == null ? HttpStatus.ACCEPTED : HttpStatus.CREATED;
            return ResponseEntity.status(estado).body(respuesta);
        } catch (SolicitudReservaService.ProductoNoDisponibleException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (SolicitudReservaService.LimiteSolicitudesException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/solicitudes-reserva/{codigo}/pago")
    public ResponseEntity<?> reportarPago(@PathVariable String codigo,
                                          @Valid @RequestBody ReportarPagoReservaRequest request) {
        try {
            solicitudReservaService.reportarPago(codigo, request);
            return ResponseEntity.ok(Map.of("mensaje", "Recibimos tu aviso. El pago queda pendiente de verificación.",
                    "estado", "PAGO_REPORTADO"));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }
}
