package com.softwareventas.api.controlador;

import com.softwareventas.api.modelo.Pedido;
import com.softwareventas.api.servicio.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "API para gestión de pedidos")
@PreAuthorize("hasAnyRole('ADMIN','VENDEDOR')")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @GetMapping
    @Operation(summary = "Listar todos los pedidos")
    public ResponseEntity<List<Pedido>> listarTodos() {
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar pedidos paginado")
    public ResponseEntity<Page<Pedido>> listarPaginado(
            @PageableDefault(size = 10, sort = "fechaPedido") Pageable pageable) {
        return ResponseEntity.ok(pedidoService.listarPaginado(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pedido por ID")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Integer id) {
        Optional<Pedido> pedido = pedidoService.buscarPorId(id);
        return pedido.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/numero/{numeroPedido}")
    @Operation(summary = "Obtener pedido por número")
    public ResponseEntity<Pedido> buscarPorNumeroPedido(@PathVariable String numeroPedido) {
        Optional<Pedido> pedido = pedidoService.buscarPorNumeroPedido(numeroPedido);
        return pedido.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{idCliente}")
    @Operation(summary = "Listar pedidos por cliente")
    public ResponseEntity<List<Pedido>> buscarPorCliente(@PathVariable Integer idCliente) {
        return ResponseEntity.ok(pedidoService.buscarPorCliente(idCliente));
    }

    @GetMapping("/cliente/{idCliente}/paginado")
    @Operation(summary = "Listar pedidos por cliente paginado")
    public ResponseEntity<Page<Pedido>> buscarPorClientePaginado(
            @PathVariable Integer idCliente,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(pedidoService.buscarPorClientePaginado(idCliente, pageable));
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Listar pedidos por estado")
    public ResponseEntity<List<Pedido>> buscarPorEstado(@PathVariable Pedido.EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.buscarPorEstado(estado));
    }

    @GetMapping("/fecha")
    @Operation(summary = "Buscar pedidos por rango de fechas")
    public ResponseEntity<List<Pedido>> buscarPorFecha(
            @RequestParam String inicio, @RequestParam String fin) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime fechaInicio = LocalDateTime.parse(inicio, formatter);
        LocalDateTime fechaFin = LocalDateTime.parse(fin, formatter);
        return ResponseEntity.ok(pedidoService.buscarPorFechaEntre(fechaInicio, fechaFin));
    }

    @GetMapping("/fecha/paginado")
    @Operation(summary = "Buscar pedidos por rango de fechas paginado")
    public ResponseEntity<Page<Pedido>> buscarPorFechaPaginado(
            @RequestParam String inicio, @RequestParam String fin,
            @PageableDefault(size = 10) Pageable pageable) {
        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        LocalDateTime fechaInicio = LocalDateTime.parse(inicio, formatter);
        LocalDateTime fechaFin = LocalDateTime.parse(fin, formatter);
        return ResponseEntity.ok(pedidoService.buscarPorFechaEntrePaginado(fechaInicio, fechaFin, pageable));
    }

    @PostMapping
    @Operation(summary = "Crear nuevo pedido")
    public ResponseEntity<?> crear(@Valid @RequestBody PedidoRequest request) {
        try {
            Pedido pedido = pedidoService.crearPedido(
                    request.getIdCliente(),
                    request.getItems(),
                    request.getMetodoPago(),
                    request.getDireccionEnvio(),
                    request.getReferenciaEnvio(),
                    request.getTelefonoContacto(),
                    request.getNotas()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage() == null ? "No se pudo crear el pedido" : e.getMessage()));
        }
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado del pedido")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable Integer id, @RequestParam Pedido.EstadoPedido estado) {
        try {
            Pedido pedido = pedidoService.actualizarEstado(id, estado);
            return ResponseEntity.ok(pedido);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Cancelar pedido")
    public ResponseEntity<Void> cancelar(@PathVariable Integer id) {
        try {
            pedidoService.cancelarPedido(id);
            return ResponseEntity.noContent().build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // DTO para crear pedido
    public static class PedidoRequest {
        @NotNull @Positive private Integer idCliente;
        @NotEmpty @Valid private List<PedidoService.DetallePedidoRequest> items;
        private Pedido.MetodoPago metodoPago;
        private String direccionEnvio;
        private String referenciaEnvio;
        private String telefonoContacto;
        private String notas;

        public Integer getIdCliente() { return idCliente; }
        public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }
        public List<PedidoService.DetallePedidoRequest> getItems() { return items; }
        public void setItems(List<PedidoService.DetallePedidoRequest> items) { this.items = items; }
        public Pedido.MetodoPago getMetodoPago() { return metodoPago; }
        public void setMetodoPago(Pedido.MetodoPago metodoPago) { this.metodoPago = metodoPago; }
        public String getDireccionEnvio() { return direccionEnvio; }
        public void setDireccionEnvio(String direccionEnvio) { this.direccionEnvio = direccionEnvio; }
        public String getReferenciaEnvio() { return referenciaEnvio; }
        public void setReferenciaEnvio(String referenciaEnvio) { this.referenciaEnvio = referenciaEnvio; }
        public String getTelefonoContacto() { return telefonoContacto; }
        public void setTelefonoContacto(String telefonoContacto) { this.telefonoContacto = telefonoContacto; }
        public String getNotas() { return notas; }
        public void setNotas(String notas) { this.notas = notas; }
    }
}
