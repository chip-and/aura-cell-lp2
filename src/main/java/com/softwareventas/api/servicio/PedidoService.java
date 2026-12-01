 package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.modelo.DetallePedido;
import com.softwareventas.api.modelo.Pedido;
import com.softwareventas.api.repositorio.CelularRepository;
import com.softwareventas.api.repositorio.ClienteRepository;
import com.softwareventas.api.repositorio.DetallePedidoRepository;
import com.softwareventas.api.repositorio.PedidoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private DetallePedidoRepository detallePedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CelularRepository celularRepository;

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Page<Pedido> listarPaginado(Pageable pageable) {
        return pedidoRepository.findAllOrderByFechaPedidoDesc(pageable);
    }

    public Optional<Pedido> buscarPorId(Integer id) {
        return pedidoRepository.findById(id);
    }

    public Optional<Pedido> buscarPorNumeroPedido(String numeroPedido) {
        return pedidoRepository.findByNumeroPedido(numeroPedido);
    }

    public List<Pedido> buscarPorCliente(Integer idCliente) {
        return pedidoRepository.findByCliente_IdCliente(idCliente);
    }

    public Page<Pedido> buscarPorClientePaginado(Integer idCliente, Pageable pageable) {
        return pedidoRepository.findByClienteOrderByFechaPedidoDesc(idCliente, pageable);
    }

    public List<Pedido> buscarPorEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }

    public List<Pedido> buscarPorFechaEntre(LocalDateTime inicio, LocalDateTime fin) {
        return pedidoRepository.findByFechaPedidoBetween(inicio, fin);
    }

    public Page<Pedido> buscarPorFechaEntrePaginado(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return pedidoRepository.findByFechaPedidoBetween(inicio, fin, pageable);
    }

    public Pedido crearPedido(Integer idCliente, List<DetallePedidoRequest> items,
                              Pedido.MetodoPago metodoPago, String direccionEnvio,
                              String referenciaEnvio, String telefonoContacto, String notas) {

        if (items == null || items.isEmpty()) throw new IllegalArgumentException("El pedido requiere al menos un producto");
        if (telefonoContacto != null && !telefonoContacto.isBlank()
                && !telefonoContacto.trim().matches("[0-9]{7,15}")) {
            throw new IllegalArgumentException("El teléfono de contacto admite solo números, entre 7 y 15 dígitos.");
        }
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con id: " + idCliente));

        Pedido pedido = new Pedido();
        pedido.setNumeroPedido(generarNumeroPedido());
        pedido.setCliente(cliente);
        pedido.setEstado(Pedido.EstadoPedido.PENDIENTE);
        pedido.setMetodoPago(metodoPago);
        pedido.setDireccionEnvio(direccionEnvio);
        pedido.setReferenciaEnvio(referenciaEnvio);
        pedido.setTelefonoContacto(telefonoContacto == null ? null : telefonoContacto.trim());
        pedido.setNotas(notas);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetallePedidoRequest item : items) {
            if (item.getIdCelular() == null || item.getCantidad() == null || item.getCantidad() < 1) {
                throw new IllegalArgumentException("Cada producto debe tener celular y cantidad válida");
            }
            Celular celular = celularRepository.findById(item.getIdCelular())
                    .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + item.getIdCelular()));

            if (!Boolean.TRUE.equals(celular.getActivo())) {
                throw new RuntimeException("El celular " + celular.getModelo() + " no está disponible");
            }

            if (celular.getStock() == null || celular.getStock() < item.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para " + celular.getModelo() +
                        ". Disponible: " + celular.getStock());
            }

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setCelular(celular);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(celular.getPrecioVenta());
            detalle.setDescuento(item.getDescuento() != null ? item.getDescuento() : BigDecimal.ZERO);
            if (detalle.getDescuento().signum() < 0 || detalle.getDescuento().compareTo(detalle.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()))) > 0) {
                throw new IllegalArgumentException("El descuento no puede superar el importe de la línea");
            }
            detalle.calcularSubtotal();

            pedido.getDetalles().add(detalle);
            subtotal = subtotal.add(detalle.getSubtotal());

            // Reducir stock
            celular.setStock(celular.getStock() - item.getCantidad());
            celularRepository.save(celular);
        }

        BigDecimal igv = subtotal.multiply(new BigDecimal("0.18")); // 18% IGV Perú
        BigDecimal descuentoTotal = pedido.getDetalles().stream()
                .map(DetallePedido::getDescuento)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        pedido.setSubtotal(subtotal);
        pedido.setIgv(igv);
        pedido.setDescuento(descuentoTotal);
        pedido.setTotal(subtotal.add(igv));

        return pedidoRepository.save(pedido);
    }

    public Pedido actualizarEstado(Integer id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Pedido no encontrado con id: " + id));

        Pedido.EstadoPedido anterior = pedido.getEstado();
        if (anterior == nuevoEstado) return pedido;
        if (!transicionPermitida(anterior, nuevoEstado)) {
            throw new IllegalStateException("No se permite cambiar el pedido de " + anterior + " a " + nuevoEstado);
        }

        if (pedido.getEstado() == Pedido.EstadoPedido.CANCELADO
                && nuevoEstado != Pedido.EstadoPedido.CANCELADO) {
            throw new IllegalStateException("No se puede reactivar un pedido cancelado");
        }
        if ((pedido.getEstado() == Pedido.EstadoPedido.ENVIADO
                || pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO)
                && nuevoEstado == Pedido.EstadoPedido.CANCELADO) {
            throw new IllegalStateException("No se puede cancelar un pedido enviado o entregado");
        }

        boolean cancelarAhora = nuevoEstado == Pedido.EstadoPedido.CANCELADO
                && pedido.getEstado() != Pedido.EstadoPedido.CANCELADO;
        boolean devolverAhora = nuevoEstado == Pedido.EstadoPedido.DEVUELTO;

        pedido.setEstado(nuevoEstado);

        switch (nuevoEstado) {
            case CONFIRMADO:
                pedido.setFechaConfirmacion(LocalDateTime.now());
                break;
            case ENVIADO:
                pedido.setFechaEnvio(LocalDateTime.now());
                break;
            case ENTREGADO:
                pedido.setFechaEntrega(LocalDateTime.now());
                break;
            case CANCELADO:
                // Devolver stock
                if (cancelarAhora || devolverAhora) for (DetallePedido detalle : pedido.getDetalles()) {
                    Celular celular = detalle.getCelular();
                    celular.setStock((celular.getStock() == null ? 0 : celular.getStock()) + detalle.getCantidad());
                    celularRepository.save(celular);
                }
                break;
            case DEVUELTO:
                for (DetallePedido detalle : pedido.getDetalles()) {
                    Celular celular = detalle.getCelular();
                    celular.setStock((celular.getStock() == null ? 0 : celular.getStock()) + detalle.getCantidad());
                    celularRepository.save(celular);
                }
                break;
        }

        return pedidoRepository.save(pedido);
    }

    private boolean transicionPermitida(Pedido.EstadoPedido actual, Pedido.EstadoPedido siguiente) {
        if (siguiente == Pedido.EstadoPedido.CANCELADO) {
            return actual == Pedido.EstadoPedido.PENDIENTE || actual == Pedido.EstadoPedido.CONFIRMADO
                    || actual == Pedido.EstadoPedido.PROCESANDO;
        }
        return switch (actual) {
            case PENDIENTE -> siguiente == Pedido.EstadoPedido.CONFIRMADO;
            case CONFIRMADO -> siguiente == Pedido.EstadoPedido.PROCESANDO;
            case PROCESANDO -> siguiente == Pedido.EstadoPedido.ENVIADO;
            case ENVIADO -> siguiente == Pedido.EstadoPedido.ENTREGADO;
            case ENTREGADO -> siguiente == Pedido.EstadoPedido.DEVUELTO;
            case CANCELADO, DEVUELTO -> false;
        };
    }

    public void cancelarPedido(Integer id) {
        actualizarEstado(id, Pedido.EstadoPedido.CANCELADO);
    }

    public boolean existePorNumeroPedido(String numeroPedido) {
        return pedidoRepository.existsByNumeroPedido(numeroPedido);
    }

    private String generarNumeroPedido() {
        String prefijo = "PED";
        String fecha = LocalDateTime.now().toString().replace("-", "").replace(":", "").substring(0, 14);
        String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String numero = prefijo + fecha + random;

        if (pedidoRepository.existsByNumeroPedido(numero)) {
            return generarNumeroPedido();
        }
        return numero;
    }

    // Clase interna para requests
    public static class DetallePedidoRequest {
        @NotNull @Positive private Integer idCelular;
        @NotNull @Positive private Integer cantidad;
        @DecimalMin("0.0")
        private BigDecimal descuento;

        public Integer getIdCelular() { return idCelular; }
        public void setIdCelular(Integer idCelular) { this.idCelular = idCelular; }
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
        public BigDecimal getDescuento() { return descuento; }
        public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
    }
}
