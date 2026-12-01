package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Compra;
import com.softwareventas.api.modelo.DetalleCompra;
import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.repositorio.CompraRepository;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.ProductoRepository;
import com.softwareventas.api.repositorio.ProveedorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class CompraService {
    private static final BigDecimal TASA_IGV = new BigDecimal("0.18");
    private final CompraRepository compraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final AuditoriaService auditoriaService;

    public CompraService(CompraRepository compraRepository, ProveedorRepository proveedorRepository,
                         ProductoRepository productoRepository, MovimientoInventarioRepository movimientoRepository,
                         AuditoriaService auditoriaService) {
        this.compraRepository = compraRepository;
        this.proveedorRepository = proveedorRepository;
        this.productoRepository = productoRepository;
        this.movimientoRepository = movimientoRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<Compra> listar() { return compraRepository.findAllByOrderByFechaCompraDesc(); }

    @Transactional(readOnly = true)
    public Compra obtener(Integer id) {
        return compraRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Compra no encontrada"));
    }

    @Transactional
    public Compra crear(Integer idProveedor, String observaciones, List<ItemInput> items) {
        if (proveedorRepository.findById(idProveedor).filter(p -> Boolean.TRUE.equals(p.getActivo())).isEmpty()) {
            throw new EntityNotFoundException("Proveedor no encontrado o inactivo");
        }
        Compra compra = new Compra();
        compra.setNumeroCompra(generarNumero());
        compra.setIdProveedor(idProveedor);
        compra.setObservaciones(observaciones);
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemInput item : items) {
            Producto producto = productoRepository.findLockedById(item.idProducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + item.idProducto()));
            if (!Boolean.TRUE.equals(producto.getActivo())) throw new IllegalArgumentException("El producto " + producto.getNombre() + " está inactivo");
            BigDecimal precio = item.precioUnitario().setScale(2, RoundingMode.HALF_UP);
            BigDecimal linea = precio.multiply(BigDecimal.valueOf(item.cantidad())).setScale(2, RoundingMode.HALF_UP);
            DetalleCompra detalle = new DetalleCompra();
            detalle.setCompra(compra);
            detalle.setIdProducto(producto.getIdproducto());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(linea);
            compra.getDetalles().add(detalle);
            subtotal = subtotal.add(linea);
        }
        BigDecimal igv = subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        compra.setSubtotal(subtotal);
        compra.setIgv(igv);
        compra.setTotal(subtotal.add(igv));
        compra.setEstado(Compra.Estado.REGISTRADA);
        compra = compraRepository.saveAndFlush(compra);
        for (DetalleCompra detalle : compra.getDetalles()) {
            Producto producto = productoRepository.findLockedById(detalle.getIdProducto()).orElseThrow();
            double anterior = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal();
            producto.setCantidadTotal(anterior + detalle.getCantidad());
            producto.setUltimoPrecioCompra(detalle.getPrecioUnitario().doubleValue());
            productoRepository.save(producto);
            guardarMovimiento(producto.getIdproducto(), detalle.getCantidad(), detalle.getPrecioUnitario(),
                    MovimientoInventario.TipoMovimiento.ENTRADA, MovimientoInventario.OrigenMovimiento.COMPRA,
                    compra.getIdCompra(), anterior);
        }
        auditoriaService.registrar("CREAR", "COMPRA", compra.getIdCompra(),
                "Compra " + compra.getNumeroCompra() + " registrada con total " + compra.getTotal());
        return compra;
    }

    @Transactional
    public void anular(Integer id) {
        Compra compra = compraRepository.findLockedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Compra no encontrada"));
        if (compra.getEstado() == Compra.Estado.ANULADA) return;
        for (DetalleCompra detalle : compra.getDetalles()) {
            Producto producto = productoRepository.findLockedById(detalle.getIdProducto())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: " + detalle.getIdProducto()));
            double anterior = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal();
            if (anterior < detalle.getCantidad()) {
                throw new IllegalStateException("No se puede anular: el stock actual de " + producto.getNombre() + " es insuficiente");
            }
            producto.setCantidadTotal(anterior - detalle.getCantidad());
            productoRepository.save(producto);
            guardarMovimiento(producto.getIdproducto(), detalle.getCantidad(), detalle.getPrecioUnitario(),
                    MovimientoInventario.TipoMovimiento.SALIDA, MovimientoInventario.OrigenMovimiento.DEVOLUCION_PROVEEDOR,
                    compra.getIdCompra(), anterior);
        }
        compra.setEstado(Compra.Estado.ANULADA);
        auditoriaService.registrar("ANULAR", "COMPRA", compra.getIdCompra(),
                "Compra anulada y stock retirado del inventario.");
    }

    private void guardarMovimiento(Integer idProducto, Integer cantidad, BigDecimal precio,
                                   MovimientoInventario.TipoMovimiento tipo, MovimientoInventario.OrigenMovimiento origen,
                                   Integer idCompra, double stockAnterior) {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(tipo);
        movimiento.setOrigen(origen);
        movimiento.setIdProducto(idProducto);
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(precio);
        movimiento.setCostoTotal(precio.multiply(BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo("COMPRA");
        movimiento.setDocumentoReferenciaId(idCompra);
        movimiento.setObservaciones(tipo == MovimientoInventario.TipoMovimiento.ENTRADA ? "Ingreso por compra" : "Anulación de compra");
        movimiento.setStockAnterior((int) stockAnterior);
        movimiento.setStockPosterior((int) (tipo == MovimientoInventario.TipoMovimiento.ENTRADA ? stockAnterior + cantidad : stockAnterior - cantidad));
        movimientoRepository.save(movimiento);
    }

    private String generarNumero() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String numero;
        do { numero = "CMP-" + fecha + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(); }
        while (compraRepository.existsByNumeroCompra(numero));
        return numero;
    }

    public record ItemInput(Integer idProducto, Integer cantidad, BigDecimal precioUnitario) {}
}
