package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.repositorio.CelularRepository;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class CelularService {

    @Autowired
    private CelularRepository celularRepository;

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Autowired
    private AuditoriaService auditoriaService;

    public List<Celular> listarTodos() {
        return celularRepository.findAllByOrderByFechaCreacionDescIdCelularDesc();
    }

    public Page<Celular> listarTodosPaginado(Pageable pageable) {
        return celularRepository.findAll(pageable);
    }

    public List<Celular> listarActivos() {
        return celularRepository.findByActivoTrueOrderByFechaCreacionDescIdCelularDesc();
    }

    public List<Celular> listarDestacados() {
        return celularRepository.findByActivoTrueAndDestacadoTrue();
    }

    public Page<Celular> listarActivosPaginado(Pageable pageable) {
        return celularRepository.findByActivoTrue(pageable);
    }

    public Optional<Celular> buscarPorId(Integer id) {
        return celularRepository.findById(id);
    }

    public Optional<Celular> buscarPorCodigo(String codigo) {
        return celularRepository.findByCodigo(codigo);
    }

    public List<Celular> buscarPorMarca(Integer idMarca) {
        return celularRepository.findByMarca_IdMarcaAndActivoTrue(idMarca);
    }

    public List<Celular> buscarPorCategoria(Integer idCategoria) {
        return celularRepository.findByCategoria_IdCategoriaAndActivoTrue(idCategoria);
    }

    public List<Celular> buscarPorMarcaYCategoria(Integer idMarca, Integer idCategoria) {
        return celularRepository.findByMarca_IdMarcaAndCategoria_IdCategoriaAndActivoTrue(idMarca, idCategoria);
    }

    public List<Celular> buscarPorModelo(String termino) {
        return celularRepository.buscarPorModelo(termino);
    }

    public List<Celular> buscarPorModeloODescripcion(String termino) {
        return celularRepository.buscarPorModeloOrDescripcion(termino);
    }

    public Page<Celular> buscarPorModeloPaginado(String termino, Pageable pageable) {
        return celularRepository.buscarPorModelo(termino, pageable);
    }

    public List<Celular> buscarPorRangoPrecio(BigDecimal precioMin, BigDecimal precioMax) {
        return celularRepository.buscarPorRangoPrecio(precioMin, precioMax);
    }

    public List<Celular> listarStockBajo() {
        return celularRepository.findProductosStockBajo();
    }

    public List<Celular> listarAgotados() {
        return celularRepository.findProductosAgotados();
    }

    public Celular guardar(Celular celular) {
        if (celular.getStock() == null) celular.setStock(0);
        validarStock(celular.getStock());
        Celular guardado = celularRepository.saveAndFlush(celular);
        if (guardado.getStock() > 0) registrarMovimientoStock(guardado, guardado.getStock(), 0,
                MovimientoInventario.TipoMovimiento.ENTRADA, "Stock inicial del celular");
        auditoriaService.registrar("CREAR", "CELULAR", guardado.getIdCelular(), "Celular creado.");
        return guardado;
    }

    public Celular actualizarImagenPrincipal(Integer id, String imagenUrl) {
        Celular celular = celularRepository.findLockedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Celular no encontrado con id: " + id));
        celular.setImagenPrincipal(imagenUrl);
        return celularRepository.save(celular);
    }

    public Celular actualizar(Integer id, Celular celularDetalles) {
        Celular celular = celularRepository.findLockedById(id)
                .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + id));
        if (celularRepository.existsByCodigoAndIdCelularNot(celularDetalles.getCodigo(), id)) {
            throw new IllegalArgumentException("Ya existe un celular con ese código");
        }
        validarStock(celularDetalles.getStock());

        celular.setModelo(celularDetalles.getModelo());
        celular.setMarca(celularDetalles.getMarca());
        celular.setCategoria(celularDetalles.getCategoria());
        celular.setCodigo(celularDetalles.getCodigo());
        celular.setDescripcion(celularDetalles.getDescripcion());
        celular.setPantallaPulgadas(celularDetalles.getPantallaPulgadas());
        celular.setResolucion(celularDetalles.getResolucion());
        celular.setProcesador(celularDetalles.getProcesador());
        celular.setRamGb(celularDetalles.getRamGb());
        celular.setAlmacenamientoGb(celularDetalles.getAlmacenamientoGb());
        celular.setCamaraTraseraMp(celularDetalles.getCamaraTraseraMp());
        celular.setCamaraFrontalMp(celularDetalles.getCamaraFrontalMp());
        celular.setBateriaMah(celularDetalles.getBateriaMah());
        celular.setSistemaOperativo(celularDetalles.getSistemaOperativo());
        celular.setColor(celularDetalles.getColor());
        celular.setPesoGramos(celularDetalles.getPesoGramos());
        celular.setConectividad(celularDetalles.getConectividad());
        celular.setPrecioCompra(celularDetalles.getPrecioCompra());
        celular.setPrecioVenta(celularDetalles.getPrecioVenta());
        if (!java.util.Objects.equals(celular.getStock(), celularDetalles.getStock())) {
            actualizarStock(id, celularDetalles.getStock());
        }
        celular.setStockMinimo(celularDetalles.getStockMinimo());
        celular.setImagenPrincipal(celularDetalles.getImagenPrincipal());
        celular.setImagenesAdicionales(celularDetalles.getImagenesAdicionales());
        celular.setActivo(celularDetalles.getActivo());
        celular.setDestacado(celularDetalles.getDestacado());

        return celularRepository.save(celular);
    }

    public Celular actualizarStock(Integer id, Integer nuevoStock) {
        validarStock(nuevoStock);
        Celular celular = celularRepository.findLockedById(id)
                .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + id));
        int anterior = celular.getStock() == null ? 0 : celular.getStock();
        if (anterior != nuevoStock) {
            MovimientoInventario.TipoMovimiento tipo = nuevoStock > anterior
                    ? MovimientoInventario.TipoMovimiento.ENTRADA : MovimientoInventario.TipoMovimiento.SALIDA;
            registrarMovimientoStock(celular, Math.abs(nuevoStock - anterior), anterior, tipo,
                    "Ajuste manual de stock del celular");
            auditoriaService.registrar("AJUSTAR_STOCK", "CELULAR", id,
                    "Stock: " + anterior + " → " + nuevoStock);
        }
        celular.setStock(nuevoStock);
        return celularRepository.save(celular);
    }

    public Celular reducirStock(Integer id, Integer cantidad) {
        validarCantidad(cantidad);
        Celular celular = celularRepository.findLockedById(id)
                .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + id));
        if (celular.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente. Disponible: " + celular.getStock());
        }
        int anterior = celular.getStock();
        celular.setStock(anterior - cantidad);
        registrarMovimientoStock(celular, cantidad, anterior, MovimientoInventario.TipoMovimiento.SALIDA,
                "Salida manual de stock del celular");
        auditoriaService.registrar("DESCONTAR_STOCK", "CELULAR", id, "Se descontaron " + cantidad + " unidades.");
        return celularRepository.save(celular);
    }

    public Celular aumentarStock(Integer id, Integer cantidad) {
        validarCantidad(cantidad);
        Celular celular = celularRepository.findLockedById(id)
                .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + id));
        int anterior = celular.getStock();
        celular.setStock(anterior + cantidad);
        registrarMovimientoStock(celular, cantidad, anterior, MovimientoInventario.TipoMovimiento.ENTRADA,
                "Entrada manual de stock del celular");
        auditoriaService.registrar("AUMENTAR_STOCK", "CELULAR", id, "Se ingresaron " + cantidad + " unidades.");
        return celularRepository.save(celular);
    }

    public void eliminar(Integer id) {
        Celular celular = celularRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Celular no encontrado con id: " + id));
        celular.setActivo(false);
        celularRepository.save(celular);
    }

    public void eliminarFisicamente(Integer id) {
        celularRepository.deleteById(id);
    }

    public boolean existePorCodigo(String codigo) {
        return celularRepository.existsByCodigo(codigo);
    }

    private void validarStock(Integer stock) {
        if (stock == null || stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
    }

    private void validarCantidad(Integer cantidad) {
        if (cantidad == null || cantidad < 1) throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
    }

    private void registrarMovimientoStock(Celular celular, int cantidad, int stockAnterior,
                                          MovimientoInventario.TipoMovimiento tipo, String observaciones) {
        if (cantidad < 1) return;
        BigDecimal costo = celular.getPrecioCompra() == null ? BigDecimal.ZERO : celular.getPrecioCompra();
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(tipo);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.AJUSTE_INVENTARIO);
        movimiento.setIdCelular(celular.getIdCelular());
        movimiento.setCantidad(cantidad);
        movimiento.setPrecioUnitario(costo);
        movimiento.setCostoTotal(costo.multiply(BigDecimal.valueOf(cantidad)));
        movimiento.setDocumentoReferenciaTipo("CELULAR");
        movimiento.setDocumentoReferenciaId(celular.getIdCelular());
        movimiento.setObservaciones(observaciones);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockPosterior(tipo == MovimientoInventario.TipoMovimiento.ENTRADA
                ? stockAnterior + cantidad : stockAnterior - cantidad);
        movimientoRepository.save(movimiento);
    }
}
