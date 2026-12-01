package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.DetalleVentaRequest;
import com.softwareventas.api.dto.VentaRequest;
import com.softwareventas.api.dto.DevolucionRequest;
import com.softwareventas.api.modelo.Comprobante;
import com.softwareventas.api.modelo.MovimientoCaja;
import com.softwareventas.api.modelo.Devolucion;
import com.softwareventas.api.modelo.DetalleDevolucion;
import com.softwareventas.api.modelo.DetalleVenta;
import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.modelo.Venta;
import com.softwareventas.api.repositorio.ComprobanteRepository;
import com.softwareventas.api.repositorio.DetalleVentaRepository;
import com.softwareventas.api.repositorio.ProductoRepository;
import com.softwareventas.api.repositorio.VentaRepository;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.DevolucionRepository;
import com.softwareventas.api.repositorio.DetalleDevolucionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import java.sql.Timestamp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class VentaService {

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Autowired
    private DetalleVentaRepository detalleRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Autowired
    private DevolucionRepository devolucionRepository;

    @Autowired
    private DetalleDevolucionRepository detalleDevolucionRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private NotificacionService notificacionService;

    @Autowired
    private CajaService cajaService;

    @Transactional
    public Venta guardarVenta(VentaRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String usuarioActual = authentication == null ? null : authentication.getName();

        if (comprobanteRepository.bloquearSerieActivaCompatible(
                request.getIdserie(), request.getIdtipoComprobante()) == null) {
            throw new IllegalArgumentException("La serie está inactiva o no corresponde al tipo de comprobante seleccionado.");
        }
        String ultimo = comprobanteRepository.obtenerUltimoNumero(request.getIdserie());

        String nuevoNumero;
        if (ultimo == null) {
            nuevoNumero = "00000001";
        } else {
            int numero = Integer.parseInt(ultimo);
            numero++;
            nuevoNumero = String.format("%08d", numero);
        }

        Comprobante comprobante = new Comprobante();
        comprobante.setIdserie(request.getIdserie());
        comprobante.setNumero(nuevoNumero);
        String moneda = request.getMoneda().trim().toUpperCase(java.util.Locale.ROOT);
        comprobante.setMoneda(moneda);
        comprobante.setIdtipoComprobantes(request.getIdtipoComprobante());
        comprobante.setIdcliente(request.getIdcliente());
        comprobante.setIgv(BigDecimal.ZERO);
        comprobante.setImporte(BigDecimal.ZERO);
        comprobante.setEstado(true);
        comprobante.setFecha(new Timestamp(System.currentTimeMillis()));

        comprobante = comprobanteRepository.save(comprobante);

        Venta venta = new Venta();
        venta.setIdcomprobante(comprobante.getIdcomprobante());
        venta.setIdcliente(request.getIdcliente());
        venta.setIdserie(request.getIdserie());
        venta.setIdtipoComprobantes(request.getIdtipoComprobante());
        venta.setMoneda(moneda);
        venta.setIgv(BigDecimal.ZERO);
        venta.setTotal(BigDecimal.ZERO);
        venta.setEstado(true);
        venta.setFecha(new Timestamp(System.currentTimeMillis()));
        venta.setFechaGarantiaHasta(venta.getFecha().toLocalDateTime().toLocalDate().plusDays(5));
        MovimientoCaja.MetodoPago metodoPago = request.getMetodoPago() == null
                ? MovimientoCaja.MetodoPago.EFECTIVO : request.getMetodoPago();
        venta.setMetodoPago(metodoPago);

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVentaRequest item : request.getProductos()) {
            Producto producto = productoRepository.findLockedById(item.getIdproducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + item.getIdproducto()));

            if (!Boolean.TRUE.equals(producto.getActivo())) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " está inactivo.");
            }

            if (producto.getCantidadTotal() == null || item.getCantidad() == null || item.getCantidad() < 1
                    || producto.getCantidadTotal() < item.getCantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para: " + producto.getNombre());
            }

            double stockAnterior = producto.getCantidadTotal();
            producto.setCantidadTotal(stockAnterior - item.getCantidad());
            productoRepository.save(producto);
            if (producto.getStockMinimo() != null && stockAnterior > producto.getStockMinimo()
                    && producto.getCantidadTotal() <= producto.getStockMinimo()) {
                notificacionService.registrar(usuarioActual, "STOCK_BAJO", "Stock bajo",
                        producto.getNombre() + " llegó a " + producto.getCantidadTotal() + " unidades.",
                        "/ventas/inventario/index.html");
            }
            guardarMovimiento(producto, item.getCantidad(), item.getPrecio(),
                    MovimientoInventario.TipoMovimiento.SALIDA,
                    MovimientoInventario.OrigenMovimiento.VENTA, comprobante.getIdcomprobante());

            DetalleVenta detalle = new DetalleVenta();
            detalle.setIdcomprobante(comprobante.getIdcomprobante());
            detalle.setIdproducto(item.getIdproducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecio().setScale(2, RoundingMode.HALF_UP));
            detalle.setCostoUnitario(java.math.BigDecimal.valueOf(
                    producto.getUltimoPrecioCompra() == null ? 0 : producto.getUltimoPrecioCompra()));

            BigDecimal subtotal = CalculoImportesVenta.subtotal(item.getCantidad(), item.getPrecio());
            detalle.setSubtotal(subtotal);

            detalleRepository.save(detalle);

            total = total.add(subtotal);
        }

        BigDecimal igv = CalculoImportesVenta.igv(total);
        BigDecimal totalConIgv = CalculoImportesVenta.total(total, igv);
        comprobante.setIgv(igv);
        comprobante.setImporte(totalConIgv);
        comprobanteRepository.save(comprobante);

        venta.setTotal(totalConIgv);
        venta.setIgv(igv);
        Venta ventaRegistrada = ventaRepository.save(venta);
        cajaService.registrarVenta(ventaRegistrada.getIdventa(), totalConIgv,
                moneda, metodoPago, usuarioActual);
        auditoriaService.registrar("CREAR", "VENTA", ventaRegistrada.getIdventa(),
                "Venta creada para comprobante " + nuevoNumero + ".");
        notificacionService.registrar(usuarioActual, "VENTA", "Venta registrada",
                "Se registró el comprobante " + nuevoNumero + " por " + String.format(java.util.Locale.forLanguageTag("es-PE"), "S/ %.2f", totalConIgv) + ".",
                "/ventas/ventas/index.html");
        return ventaRegistrada;
    }

    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    public Venta obtenerPorId(Integer id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada con ID: " + id));
    }

    public List<Venta> obtenerPorCliente(Integer idCliente) {
        return ventaRepository.findByIdcliente(idCliente);
    }

    public List<Venta> obtenerPorComprobante(Integer idComprobante) {
        return ventaRepository.findByIdcomprobante(idComprobante);
    }

    @Transactional
    public void anularVenta(Integer id) {
        Venta venta = ventaRepository.findLockedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada con ID: " + id));
        if (Boolean.FALSE.equals(venta.getEstado())) {
            return;
        }
        List<DetalleVenta> detalles = detalleRepository.findByIdcomprobante(venta.getIdcomprobante());
        List<Devolucion> devolucionesAnteriores = devolucionRepository.findByIdVentaOrderByFechaDesc(id);
        BigDecimal baseVenta = baseVenta(detalles);
        BigDecimal baseYaDevuelta = baseDevuelta(devolucionesAnteriores);
        BigDecimal totalVenta = importeSeguro(venta.getTotal());
        BigDecimal valorYaDevuelto = valorBruto(baseYaDevuelta, baseVenta, totalVenta);
        BigDecimal reembolsoPendiente = totalVenta
                .subtract(valorYaDevuelto).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        cajaService.registrarAnulacion(id, reembolsoPendiente,
                venta.getMoneda() == null ? "PEN" : venta.getMoneda(),
                authentication == null ? null : authentication.getName());
        for (DetalleVenta detalle : detalles) {
            int cantidadRestante = detalle.getCantidad() - detalleDevolucionRepository.cantidadDevuelta(detalle.getIddetalle());
            if (cantidadRestante <= 0) continue;
            Producto producto = productoRepository.findLockedById(detalle.getIdproducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + detalle.getIdproducto()));
            double anterior = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal();
            producto.setCantidadTotal(anterior + cantidadRestante);
            productoRepository.save(producto);
            guardarMovimiento(producto, cantidadRestante, detalle.getPrecioUnitario(),
                    MovimientoInventario.TipoMovimiento.ENTRADA,
                    MovimientoInventario.OrigenMovimiento.DEVOLUCION_CLIENTE, venta.getIdventa(), anterior);
        }
        venta.setEstado(false);
        comprobanteRepository.findById(venta.getIdcomprobante()).ifPresent(comprobante -> {
            comprobante.setEstado(false);
            comprobanteRepository.save(comprobante);
        });
        ventaRepository.save(venta);
        auditoriaService.registrar("ANULAR", "VENTA", venta.getIdventa(),
                "Venta anulada y stock restituido según cantidades pendientes.");
    }

    @Transactional
    public Devolucion registrarDevolucion(Integer idVenta, DevolucionRequest request) {
        Venta venta = ventaRepository.findLockedById(idVenta)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada con ID: " + idVenta));
        if (!Boolean.TRUE.equals(venta.getEstado())) {
            throw new IllegalArgumentException("No se puede devolver una venta anulada.");
        }
        if (venta.getFecha() == null) {
            throw new IllegalArgumentException("No se puede verificar el plazo de devolución porque la venta no tiene fecha registrada.");
        }
        LocalDate fechaVenta = venta.getFecha().toLocalDateTime().toLocalDate();
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        if (fechaVenta.isAfter(hoy) || hoy.isAfter(fechaVenta.plusDays(5))) {
            throw new IllegalArgumentException("Las devoluciones solo se aceptan hasta 5 días calendario después de la fecha de venta.");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<DetalleVenta> detallesVenta = detalleRepository.findByIdcomprobante(venta.getIdcomprobante());
        Map<Integer, DetalleVenta> detallesPorId = new LinkedHashMap<>();
        detallesVenta.forEach(detalle -> detallesPorId.put(detalle.getIddetalle(), detalle));
        Map<Integer, Integer> cantidades = new LinkedHashMap<>();
        for (DevolucionRequest.Item item : request.items()) {
            cantidades.merge(item.idDetalleVenta(), item.cantidad(), Integer::sum);
        }
        if (cantidades.isEmpty()) throw new IllegalArgumentException("Selecciona al menos un producto para devolver.");

        BigDecimal baseVenta = baseVenta(detallesVenta);
        BigDecimal baseAnteriormenteDevuelta = baseDevuelta(
                devolucionRepository.findByIdVentaOrderByFechaDesc(idVenta));
        BigDecimal baseDevolucionActual = BigDecimal.ZERO;
        for (var item : cantidades.entrySet()) {
            DetalleVenta detalle = detallesPorId.get(item.getKey());
            if (detalle == null) throw new IllegalArgumentException("El producto seleccionado no pertenece a esta venta.");
            int yaDevuelta = detalleDevolucionRepository.cantidadDevuelta(detalle.getIddetalle());
            if (yaDevuelta + item.getValue() > detalle.getCantidad()) {
                throw new IllegalArgumentException("La cantidad a devolver supera lo pendiente para el detalle " + detalle.getIddetalle() + ".");
            }
            baseDevolucionActual = baseDevolucionActual.add(precioUnitario(detalle)
                    .multiply(BigDecimal.valueOf(item.getValue())));
        }

        BigDecimal totalVenta = importeSeguro(venta.getTotal());
        BigDecimal valorDevueltoAntes = valorBruto(baseAnteriormenteDevuelta, baseVenta, totalVenta);
        BigDecimal valorDevueltoAcumulado = valorBruto(baseAnteriormenteDevuelta.add(baseDevolucionActual), baseVenta, totalVenta);
        BigDecimal importeDevolucion = valorDevueltoAcumulado.subtract(valorDevueltoAntes)
                .max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal importeReembolsado = request.metodoReembolso() == null ? BigDecimal.ZERO : importeDevolucion;

        Devolucion devolucion = new Devolucion();
        devolucion.setIdVenta(idVenta);
        devolucion.setMotivo(request.motivo().trim());
        devolucion.setUsuario(authentication == null ? null : authentication.getName());
        devolucion.setImporteDevolucion(importeDevolucion);
        devolucion.setImporteReembolsado(importeReembolsado);
        devolucion.setMetodoReembolso(request.metodoReembolso());
        devolucion = devolucionRepository.save(devolucion);

        for (var item : cantidades.entrySet()) {
            DetalleVenta detalle = detallesPorId.get(item.getKey());
            Producto producto = productoRepository.findLockedById(detalle.getIdproducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + detalle.getIdproducto()));
            int anterior = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal().intValue();
            producto.setCantidadTotal((double) (anterior + item.getValue()));
            productoRepository.save(producto);
            guardarMovimiento(producto, item.getValue(), detalle.getPrecioUnitario(),
                    MovimientoInventario.TipoMovimiento.ENTRADA,
                    MovimientoInventario.OrigenMovimiento.DEVOLUCION_CLIENTE, devolucion.getId(), anterior);

            DetalleDevolucion linea = new DetalleDevolucion();
            linea.setIdDevolucion(devolucion.getId());
            linea.setIdDetalleVenta(detalle.getIddetalle());
            linea.setCantidad(item.getValue());
            linea.setPrecioUnitario(detalle.getPrecioUnitario());
            detalleDevolucionRepository.save(linea);
        }
        if (importeReembolsado.signum() > 0) {
            cajaService.registrarDevolucion(devolucion.getId(), importeReembolsado,
                    venta.getMoneda() == null ? "PEN" : venta.getMoneda(), request.metodoReembolso(),
                    authentication == null ? null : authentication.getName());
        }
        auditoriaService.registrar("DEVOLVER", "VENTA", idVenta,
                "Devolución " + devolucion.getId() + ": " + cantidades.size() + " línea(s). Motivo: " + request.motivo().trim());
        return devolucion;
    }

    public List<Devolucion> listarDevoluciones(Integer idVenta) {
        if (!ventaRepository.existsById(idVenta)) {
            throw new EntityNotFoundException("Venta no encontrada con ID: " + idVenta);
        }
        return devolucionRepository.findByIdVentaOrderByFechaDesc(idVenta);
    }

    public List<DetalleDevolucion> listarDetallesDevolucion(Integer idVenta) {
        List<Devolucion> devoluciones = listarDevoluciones(idVenta);
        return devoluciones.stream().flatMap(d -> detalleDevolucionRepository.findByIdDevolucion(d.getId()).stream()).toList();
    }

    public List<DetalleVenta> listarDetalles(Integer idVenta) {
        Venta venta = obtenerPorId(idVenta);
        return detalleRepository.findByIdcomprobante(venta.getIdcomprobante());
    }

    private void guardarMovimiento(Producto producto, Integer cantidad, java.math.BigDecimal precio,
                                   MovimientoInventario.TipoMovimiento tipo,
                                   MovimientoInventario.OrigenMovimiento origen, Integer referenciaId) {
        double stockActual = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal();
        double stockAnterior = tipo == MovimientoInventario.TipoMovimiento.SALIDA
                ? stockActual + cantidad : stockActual - cantidad;
        guardarMovimiento(producto, cantidad, precio, tipo, origen, referenciaId, stockAnterior);
    }

    private void guardarMovimiento(Producto producto, Integer cantidad, java.math.BigDecimal precio,
                                   MovimientoInventario.TipoMovimiento tipo,
                                   MovimientoInventario.OrigenMovimiento origen, Integer referenciaId, double stockAnterior) {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(tipo);
        movimiento.setOrigen(origen);
        movimiento.setIdProducto(producto.getIdproducto());
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(precio);
        movimiento.setCostoTotal(precio.multiply(java.math.BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo(origen.name());
        movimiento.setDocumentoReferenciaId(referenciaId);
        movimiento.setObservaciones(origen == MovimientoInventario.OrigenMovimiento.VENTA ? "Salida por venta" : "Devolución por anulación de venta");
        int anterior = (int) Math.round(stockAnterior);
        movimiento.setStockAnterior(anterior);
        movimiento.setStockPosterior(tipo == MovimientoInventario.TipoMovimiento.ENTRADA ? anterior + cantidad : anterior - cantidad);
        movimientoRepository.save(movimiento);
    }

    private BigDecimal baseVenta(List<DetalleVenta> detalles) {
        return detalles.stream().map(this::subtotalDetalle)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal baseDevuelta(List<Devolucion> devoluciones) {
        BigDecimal base = BigDecimal.ZERO;
        for (Devolucion devolucion : devoluciones) {
            for (DetalleDevolucion detalle : detalleDevolucionRepository.findByIdDevolucion(devolucion.getId())) {
                base = base.add(detalle.getPrecioUnitario()
                        .multiply(BigDecimal.valueOf(detalle.getCantidad())));
            }
        }
        return base;
    }

    private BigDecimal subtotalDetalle(DetalleVenta detalle) {
        if (detalle.getSubtotal() != null) {
            return detalle.getSubtotal();
        }
        return precioUnitario(detalle).multiply(BigDecimal.valueOf(detalle.getCantidad()));
    }

    private BigDecimal precioUnitario(DetalleVenta detalle) {
        return detalle.getPrecioUnitario();
    }

    private BigDecimal importeSeguro(BigDecimal importe) {
        return importe == null ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : importe.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal valorBruto(BigDecimal baseDevuelta, BigDecimal baseVenta, BigDecimal totalVenta) {
        if (baseVenta.signum() <= 0 || baseDevuelta.signum() <= 0) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (baseDevuelta.compareTo(baseVenta) >= 0) return totalVenta.setScale(2, RoundingMode.HALF_UP);
        return totalVenta.multiply(baseDevuelta).divide(baseVenta, 2, RoundingMode.HALF_UP);
    }
}
