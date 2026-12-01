package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository repository;

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Producto> listarActivos() {
        return repository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Producto obtenerPorId(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorTermino(String termino) {
        return repository.buscarPorTermino(termino);
    }

    @Transactional(readOnly = true)
    public List<Producto> listarStockBajo() {
        return repository.findProductosStockBajo();
    }

    @Transactional(readOnly = true)
    public List<Producto> listarAgotados() {
        return repository.findProductosAgotados();
    }

    @Transactional
    public Producto crear(Producto producto) {
        if (repository.existsByCodigo(producto.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un producto con ese c\u00f3digo");
        }
        // Set default values if not provided
        if (producto.getCantidadTotal() == null) producto.setCantidadTotal(0.0);
        if (producto.getStockMinimo() == null) producto.setStockMinimo(0.0);
        if (producto.getUltimoPrecioCompra() == null) producto.setUltimoPrecioCompra(0.0);
        if (producto.getPrecioVenta() == null) producto.setPrecioVenta(0.0);
        Producto guardado = repository.saveAndFlush(producto);
        if (guardado.getCantidadTotal() != null && guardado.getCantidadTotal() > 0) {
            registrarMovimientoInicial(guardado, guardado.getCantidadTotal().intValue());
        }
        auditoriaService.registrar("CREAR", "PRODUCTO", guardado.getIdproducto(), "Producto creado.");
        return guardado;
    }

    @Transactional
    public Producto actualizar(Integer id, Producto datos) {
        Producto existente = repository.findLockedById(id)
            .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con ID: " + id));

        if (repository.existsByCodigoAndIdproductoNot(datos.getCodigo(), id)) {
            throw new IllegalArgumentException("Ya existe otro producto con ese c\u00f3digo");
        }

        existente.setNombre(datos.getNombre());
        existente.setIdmarca(datos.getIdmarca());
        existente.setIdcategoria(datos.getIdcategoria());
        existente.setIdpresentacion(datos.getIdpresentacion());
        existente.setIdunidadMedida(datos.getIdunidadMedida());
        existente.setCodigo(datos.getCodigo());
        double stockAnterior = existente.getCantidadTotal() == null ? 0 : existente.getCantidadTotal();
        double stockNuevo = datos.getCantidadTotal() == null ? stockAnterior : datos.getCantidadTotal();
        if (stockNuevo < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        existente.setCantidadTotal(stockNuevo);
        existente.setStockMinimo(datos.getStockMinimo());
        existente.setUltimoPrecioCompra(datos.getUltimoPrecioCompra());
        existente.setPrecioVenta(datos.getPrecioVenta());
        existente.setActivo(Boolean.TRUE.equals(datos.getActivo()));

        Producto actualizado = repository.save(existente);
        if (stockNuevo != stockAnterior) {
            int diferencia = (int) Math.round(Math.abs(stockNuevo - stockAnterior));
            guardarMovimientoStock(actualizado, diferencia, (int) Math.round(stockAnterior),
                    stockNuevo > stockAnterior ? MovimientoInventario.TipoMovimiento.ENTRADA
                            : MovimientoInventario.TipoMovimiento.SALIDA,
                    "Ajuste manual de stock del producto");
            auditoriaService.registrar("AJUSTAR_STOCK", "PRODUCTO", id,
                    "Stock: " + stockAnterior + " → " + stockNuevo);
        }
        return actualizado;
    }

    @Transactional
    public void descontarStock(Integer idproducto, Integer cantidad) {
        if (cantidad == null || cantidad < 1) throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        Producto producto = repository.findLockedById(idproducto)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con ID: " + idproducto));
        if (!Boolean.TRUE.equals(producto.getActivo())) throw new IllegalArgumentException("El producto está inactivo");
        int anterior = producto.getCantidadTotal() == null ? 0 : producto.getCantidadTotal().intValue();
        if (anterior < cantidad) throw new IllegalStateException("Stock insuficiente. Disponible: " + anterior);
        producto.setCantidadTotal((double) (anterior - cantidad));
        repository.save(producto);

        java.math.BigDecimal costo = java.math.BigDecimal.valueOf(producto.getUltimoPrecioCompra() == null ? 0 : producto.getUltimoPrecioCompra());
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(MovimientoInventario.TipoMovimiento.SALIDA);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.AJUSTE_INVENTARIO);
        movimiento.setIdProducto(idproducto);
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(costo);
        movimiento.setCostoTotal(costo.multiply(java.math.BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo("AJUSTE");
        movimiento.setObservaciones("Descuento de stock registrado por API");
        movimiento.setStockAnterior(anterior);
        movimiento.setStockPosterior(anterior - cantidad);
        movimientoRepository.save(movimiento);
        auditoriaService.registrar("DESCONTAR_STOCK", "PRODUCTO", idproducto,
                "Se descontaron " + cantidad + " unidades por ajuste manual.");
    }

    private void registrarMovimientoInicial(Producto producto, int cantidad) {
        guardarMovimientoStock(producto, cantidad, 0, MovimientoInventario.TipoMovimiento.ENTRADA,
                "Stock inicial del producto");
    }

    private void guardarMovimientoStock(Producto producto, int cantidad, int stockAnterior,
                                        MovimientoInventario.TipoMovimiento tipo, String observaciones) {
        if (cantidad < 1) return;
        java.math.BigDecimal costo = java.math.BigDecimal.valueOf(producto.getUltimoPrecioCompra() == null ? 0 : producto.getUltimoPrecioCompra());
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(tipo);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.AJUSTE_INVENTARIO);
        movimiento.setIdProducto(producto.getIdproducto());
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(costo);
        movimiento.setCostoTotal(costo.multiply(java.math.BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo("PRODUCTO");
        movimiento.setDocumentoReferenciaId(producto.getIdproducto());
        movimiento.setObservaciones(observaciones);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockPosterior(tipo == MovimientoInventario.TipoMovimiento.ENTRADA
                ? stockAnterior + cantidad : stockAnterior - cantidad);
        movimientoRepository.save(movimiento);
    }

    @Transactional
    public void eliminar(Integer id) {
        Producto existente = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con ID: " + id));
        existente.setActivo(false);
        repository.save(existente);
    }
}
