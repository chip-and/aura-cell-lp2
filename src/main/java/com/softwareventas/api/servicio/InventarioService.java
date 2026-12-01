package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.ProductoRepository;
import com.softwareventas.api.repositorio.CelularRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class InventarioService {

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CelularRepository celularRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public Page<MovimientoInventario> listarMovimientos(Pageable pageable) {
        return movimientoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovimientoInventario> buscarPorProducto(Integer idProducto, Pageable pageable) {
        return movimientoRepository.findByIdProductoOrderByFechaDesc(idProducto, pageable);
    }

    @Transactional(readOnly = true)
    public Page<MovimientoInventario> buscarPorFecha(LocalDateTime inicio, LocalDateTime fin, Pageable pageable) {
        return movimientoRepository.findByFechaMovimientoBetween(inicio, fin, pageable);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> obtenerKardex(Integer idProducto, LocalDateTime inicio, LocalDateTime fin) {
        return movimientoRepository.findByIdProductoAndFechaMovimientoBetween(idProducto, inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> obtenerKardexCelular(Integer idCelular, LocalDateTime inicio, LocalDateTime fin) {
        return movimientoRepository.findByIdCelularAndFechaMovimientoBetween(idCelular, inicio, fin);
    }

    @Transactional
    public MovimientoInventario registrarEntrada(Integer idProducto, Integer cantidad, BigDecimal precioUnitario,
                                                 String origen, Integer documentoRefId, String observaciones, Integer idUsuario) {
        validarMovimiento(cantidad, precioUnitario, origen);
        Producto producto = productoRepository.findLockedById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        Integer stockAnterior = producto.getCantidadTotal() != null ? producto.getCantidadTotal().intValue() : 0;
        Integer stockPosterior = stockAnterior + cantidad;

        producto.setCantidadTotal((double) stockPosterior);
        producto.setUltimoPrecioCompra(precioUnitario.doubleValue());
        productoRepository.save(producto);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(MovimientoInventario.TipoMovimiento.ENTRADA);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.valueOf(origen.toUpperCase()));
        movimiento.setIdProducto(idProducto);
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(precioUnitario);
        movimiento.setCostoTotal(precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo(origen.toUpperCase());
        movimiento.setDocumentoReferenciaId(documentoRefId);
        movimiento.setObservaciones(observaciones);
        movimiento.setIdUsuario(idUsuario);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockPosterior(stockPosterior);

        MovimientoInventario guardado = movimientoRepository.save(movimiento);
        auditoriaService.registrar("ENTRADA_MANUAL", "PRODUCTO", idProducto,
                "Cantidad " + cantidad + "; stock " + stockAnterior + " → " + stockPosterior + ". " + (observaciones == null ? "" : observaciones));
        return guardado;
    }

    @Transactional
    public MovimientoInventario registrarSalida(Integer idProducto, Integer cantidad, BigDecimal precioUnitario,
                                                String origen, Integer documentoRefId, String observaciones, Integer idUsuario) {
        validarMovimiento(cantidad, precioUnitario, origen);
        Producto producto = productoRepository.findLockedById(idProducto)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        Integer stockAnterior = producto.getCantidadTotal() != null ? producto.getCantidadTotal().intValue() : 0;

        if (stockAnterior < cantidad) {
            throw new RuntimeException("Stock insuficiente. Disponible: " + stockAnterior);
        }

        Integer stockPosterior = stockAnterior - cantidad;
        producto.setCantidadTotal((double) stockPosterior);
        productoRepository.save(producto);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(MovimientoInventario.TipoMovimiento.SALIDA);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.valueOf(origen.toUpperCase()));
        movimiento.setIdProducto(idProducto);
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(precioUnitario);
        movimiento.setCostoTotal(precioUnitario.multiply(BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo(origen.toUpperCase());
        movimiento.setDocumentoReferenciaId(documentoRefId);
        movimiento.setObservaciones(observaciones);
        movimiento.setIdUsuario(idUsuario);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockPosterior(stockPosterior);

        MovimientoInventario guardado = movimientoRepository.save(movimiento);
        auditoriaService.registrar("SALIDA_MANUAL", "PRODUCTO", idProducto,
                "Cantidad " + cantidad + "; stock " + stockAnterior + " → " + stockPosterior + ". " + (observaciones == null ? "" : observaciones));
        return guardado;
    }

    @Transactional(readOnly = true)
    public Object obtenerResumenInventario() {
        List<Producto> productos = productoRepository.findAll();
        List<Celular> celulares = celularRepository.findAll();

        long totalProductos = productos.stream().filter(p -> Boolean.TRUE.equals(p.getActivo())).count();
        long totalCelulares = celulares.stream().filter(c -> Boolean.TRUE.equals(c.getActivo())).count();

        BigDecimal valorInventarioProductos = productos.stream()
                .filter(p -> p.getActivo() != null && p.getActivo())
                .map(p -> {
                    Double cant = p.getCantidadTotal();
                    Double precio = p.getUltimoPrecioCompra();
                    if (cant == null || precio == null) return BigDecimal.ZERO;
                    return BigDecimal.valueOf(cant).multiply(BigDecimal.valueOf(precio));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valorInventarioCelulares = celulares.stream()
                .filter(c -> c.getActivo() != null && c.getActivo())
                .map(c -> {
                    Integer stock = c.getStock();
                    BigDecimal precio = c.getPrecioCompra();
                    if (stock == null || precio == null) return BigDecimal.ZERO;
                    return BigDecimal.valueOf(stock).multiply(precio);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long productosStockBajo = productos.stream()
                .filter(p -> p.getActivo() != null && p.getActivo()
                        && p.getCantidadTotal() != null && p.getStockMinimo() != null
                        && p.getCantidadTotal() <= p.getStockMinimo() && p.getCantidadTotal() > 0)
                .count();

        long celularesStockBajo = celulares.stream()
                .filter(c -> c.getActivo() != null && c.getActivo()
                        && c.getStock() != null && c.getStockMinimo() != null
                        && c.getStock() <= c.getStockMinimo() && c.getStock() > 0)
                .count();

        return new ResumenInventario(
                totalProductos,
                totalCelulares,
                valorInventarioProductos,
                valorInventarioCelulares,
                productosStockBajo,
                celularesStockBajo
        );
    }

    @Transactional(readOnly = true)
    public List<Producto> obtenerProductosStockBajo() {
        return productoRepository.findProductosStockBajo();
    }

    @Transactional(readOnly = true)
    public List<Celular> obtenerCelularesStockBajo() {
        return celularRepository.findProductosStockBajo();
    }

    private void validarMovimiento(Integer cantidad, BigDecimal precio, String origen) {
        if (cantidad == null || cantidad < 1) throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        if (precio == null || precio.signum() < 0) throw new IllegalArgumentException("El precio unitario no puede ser negativo");
        if (origen == null || origen.isBlank()) throw new IllegalArgumentException("El origen del movimiento es obligatorio");
        try { MovimientoInventario.OrigenMovimiento.valueOf(origen.toUpperCase()); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("Origen de movimiento no válido: " + origen); }
        if (!MovimientoInventario.OrigenMovimiento.AJUSTE_INVENTARIO.name().equals(origen.toUpperCase())) {
            throw new IllegalArgumentException("Los movimientos manuales deben usar origen AJUSTE_INVENTARIO.");
        }
    }

    public record ResumenInventario(
            long totalProductos,
            long totalCelulares,
            BigDecimal valorInventarioProductos,
            BigDecimal valorInventarioCelulares,
            long productosStockBajo,
            long celularesStockBajo
    ) {}
}
