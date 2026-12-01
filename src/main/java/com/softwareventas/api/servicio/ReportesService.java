package com.softwareventas.api.servicio;

import com.softwareventas.api.repositorio.*;
import com.softwareventas.api.modelo.*;
import jakarta.persistence.EntityNotFoundException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportesService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private DetalleDevolucionRepository detalleDevolucionRepository;

    @Autowired
    private ComprobanteRepository comprobanteRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private CompraRepository compraRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CelularRepository celularRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Transactional(readOnly = true)
    public byte[] generarReporteVentasExcel(LocalDateTime inicio, LocalDateTime fin) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Ventas");

            Row header = sheet.createRow(0);
            String[] headers = {"N\u00b0 Comprobante", "Fecha", "Cliente", "Moneda", "Subtotal", "IGV", "Total", "Devuelto (sin IGV)", "Venta neta (sin IGV)", "Costo de ventas", "Margen bruto", "Estado"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            List<Venta> ventas = ventaRepository.findByFechaBetween(
                    java.sql.Timestamp.valueOf(inicio), java.sql.Timestamp.valueOf(fin));

            int rowNum = 1;
            for (Venta v : ventas) {
                Row row = sheet.createRow(rowNum++);
                List<DetalleVenta> detalles = detalleVentaRepository.findByIdcomprobante(v.getIdcomprobante());
                boolean costoHistoricoCompleto = !detalles.isEmpty() && detalles.stream()
                        .allMatch(detalle -> detalle.getCostoUnitario() != null && detalle.getCostoUnitario().signum() > 0);
                BigDecimal devolucionBase = BigDecimal.ZERO;
                BigDecimal costoNeto = BigDecimal.ZERO;
                for (DetalleVenta detalle : detalles) {
                    int devuelto = detalleDevolucionRepository.findByIdDetalleVenta(detalle.getIddetalle()).stream()
                            .mapToInt(DetalleDevolucion::getCantidad).sum();
                    devolucionBase = devolucionBase.add(detalle.getPrecioUnitario()
                            .multiply(BigDecimal.valueOf(devuelto)));
                    costoNeto = costoNeto.add(detalle.getCostoUnitario()
                            .multiply(BigDecimal.valueOf(Math.max(0, detalle.getCantidad() - devuelto))));
                }
                BigDecimal total = v.getTotal() == null ? BigDecimal.ZERO : v.getTotal();
                BigDecimal igv = v.getIgv() == null ? BigDecimal.ZERO : v.getIgv();
                BigDecimal base = total.subtract(igv);
                if (!Boolean.TRUE.equals(v.getEstado())) base = BigDecimal.ZERO;
                BigDecimal ventaNeta = base.subtract(devolucionBase).max(BigDecimal.ZERO);
                if (!Boolean.TRUE.equals(v.getEstado())) costoNeto = BigDecimal.ZERO;
                row.createCell(0).setCellValue(v.getIdcomprobante() != null ? v.getIdcomprobante().toString() : "");
                row.createCell(1).setCellValue(v.getFecha() != null ? v.getFecha().toString() : "");
                row.createCell(2).setCellValue(v.getCliente() != null ? v.getCliente().getNombres() + " " + v.getCliente().getApellidos() : "");
                row.createCell(3).setCellValue(v.getMoneda());
                row.createCell(4).setCellValue(v.getTotal() != null && v.getIgv() != null ? base.doubleValue() : 0);
                row.createCell(5).setCellValue(v.getIgv() != null ? v.getIgv().doubleValue() : 0);
                row.createCell(6).setCellValue(v.getTotal() != null ? v.getTotal().doubleValue() : 0);
                row.createCell(7).setCellValue(devolucionBase.doubleValue());
                row.createCell(8).setCellValue(ventaNeta.doubleValue());
                if (costoHistoricoCompleto) {
                    row.createCell(9).setCellValue(costoNeto.doubleValue());
                    row.createCell(10).setCellValue(ventaNeta.subtract(costoNeto).doubleValue());
                } else {
                    row.createCell(9).setCellValue("Sin costo histórico");
                    row.createCell(10).setCellValue("No disponible");
                }
                row.createCell(11).setCellValue(v.getEstado() != null && v.getEstado() ? "ACTIVO" : "ANULADO");
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando reporte Excel: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public byte[] generarReporteComprasExcel(LocalDateTime inicio, LocalDateTime fin) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Compras");

            Row header = sheet.createRow(0);
            String[] headers = {"N\u00b0 Compra", "Fecha", "Proveedor", "Subtotal", "IGV", "Total", "Estado"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            List<Compra> compras = compraRepository.findByFechaCompraBetweenOrderByFechaCompraDesc(inicio, fin);

            int rowNum = 1;
            for (Compra p : compras) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(p.getNumeroCompra());
                row.createCell(1).setCellValue(p.getFechaCompra() != null ? p.getFechaCompra().toString() : "");
                row.createCell(2).setCellValue(proveedorRepository.findById(p.getIdProveedor()).map(Proveedor::getEmpresa).orElse(""));
                row.createCell(3).setCellValue(p.getSubtotal() != null ? p.getSubtotal().doubleValue() : 0);
                row.createCell(4).setCellValue(p.getIgv() != null ? p.getIgv().doubleValue() : 0);
                row.createCell(5).setCellValue(p.getTotal() != null ? p.getTotal().doubleValue() : 0);
                row.createCell(6).setCellValue(p.getEstado() != null ? p.getEstado().name() : "");
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando reporte Excel: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public byte[] generarReporteStockExcel() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Stock");

            Row header = sheet.createRow(0);
            String[] headers = {"Tipo", "C\u00f3digo", "Nombre", "Stock Actual", "Stock M\u00ednimo", "Precio Compra", "Valor Stock", "Estado Stock"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            int rowNum = 1;

            List<Producto> productos = productoRepository.findAll();
            for (Producto p : productos) {
                if (p.getActivo() != null && p.getActivo()) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue("PRODUCTO");
                    row.createCell(1).setCellValue(p.getCodigo());
                    row.createCell(2).setCellValue(p.getNombre());
                    row.createCell(3).setCellValue(p.getCantidadTotal() != null ? p.getCantidadTotal().intValue() : 0);
                    row.createCell(4).setCellValue(p.getStockMinimo() != null ? p.getStockMinimo().intValue() : 0);
                    row.createCell(5).setCellValue(p.getUltimoPrecioCompra() != null ? p.getUltimoPrecioCompra().doubleValue() : 0);
                    row.createCell(6).setCellValue(p.getCantidadTotal() != null && p.getUltimoPrecioCompra() != null
                            ? p.getCantidadTotal() * p.getUltimoPrecioCompra() : 0);
                    row.createCell(7).setCellValue(p.getCantidadTotal() != null && p.getStockMinimo() != null
                            && p.getCantidadTotal() <= p.getStockMinimo() && p.getCantidadTotal() > 0 ? "BAJO" : "OK");
                }
            }

            List<Celular> celulares = celularRepository.findAll();
            for (Celular c : celulares) {
                if (c.getActivo() != null && c.getActivo()) {
                    Row row = sheet.createRow(rowNum++);
                    row.createCell(0).setCellValue("CELULAR");
                    row.createCell(1).setCellValue(c.getCodigo());
                    row.createCell(2).setCellValue(c.getModelo());
                    row.createCell(3).setCellValue(c.getStock() != null ? c.getStock() : 0);
                    row.createCell(4).setCellValue(c.getStockMinimo() != null ? c.getStockMinimo() : 0);
                    row.createCell(5).setCellValue(c.getPrecioCompra() != null ? c.getPrecioCompra().doubleValue() : 0);
                    row.createCell(6).setCellValue(c.getStock() != null && c.getPrecioCompra() != null
                            ? c.getStock() * c.getPrecioCompra().doubleValue() : 0);
                    row.createCell(7).setCellValue(c.getStock() != null && c.getStockMinimo() != null
                            && c.getStock() <= c.getStockMinimo() && c.getStock() > 0 ? "BAJO" : "OK");
                }
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando reporte Excel: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public byte[] generarReporteClientesExcel() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Clientes");

            Row header = sheet.createRow(0);
            String[] headers = {"ID", "Nombres", "Apellidos", "Documento", "Email", "Tel\u00e9fono", "Direcci\u00f3n", "Fecha Registro", "Activo"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            List<Cliente> clientes = clienteRepository.findAll();
            int rowNum = 1;
            for (Cliente c : clientes) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(c.getIdCliente());
                row.createCell(1).setCellValue(c.getNombres());
                row.createCell(2).setCellValue(c.getApellidos());
                row.createCell(3).setCellValue(c.getNumeroDocumento());
                row.createCell(4).setCellValue(c.getEmail());
                row.createCell(5).setCellValue(c.getTelefono());
                row.createCell(6).setCellValue(c.getDireccion());
                row.createCell(7).setCellValue(c.getFechaRegistro() != null ? c.getFechaRegistro().toString() : "");
                row.createCell(8).setCellValue(c.getActivo() != null && c.getActivo() ? "ACTIVO" : "INACTIVO");
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando reporte Excel: " + e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public byte[] generarKardexExcel(Integer idProducto, LocalDateTime inicio, LocalDateTime fin) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Kardex");

            Row header = sheet.createRow(0);
            String[] headers = {"Fecha", "Tipo", "Origen", "Doc. Referencia", "Cantidad", "Precio Unit.", "Costo Total", "Stock Ant.", "Stock Post.", "Observaciones"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }

            List<MovimientoInventario> movimientos = movimientoRepository.findByIdProductoAndFechaMovimientoBetween(idProducto, inicio, fin);

            int rowNum = 1;
            for (MovimientoInventario m : movimientos) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(m.getFechaMovimiento() != null ? m.getFechaMovimiento().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "");
                row.createCell(1).setCellValue(m.getTipoMovimiento() != null ? m.getTipoMovimiento().name() : "");
                row.createCell(2).setCellValue(m.getOrigen() != null ? m.getOrigen().name() : "");
                row.createCell(3).setCellValue(m.getDocumentoReferenciaTipo() + " " + (m.getDocumentoReferenciaId() != null ? m.getDocumentoReferenciaId() : ""));
                row.createCell(4).setCellValue(m.getCantidad());
                row.createCell(5).setCellValue(m.getPrecioUnitario() != null ? m.getPrecioUnitario().doubleValue() : 0);
                row.createCell(6).setCellValue(m.getCostoTotal() != null ? m.getCostoTotal().doubleValue() : 0);
                row.createCell(7).setCellValue(m.getStockAnterior() != null ? m.getStockAnterior() : 0);
                row.createCell(8).setCellValue(m.getStockPosterior() != null ? m.getStockPosterior() : 0);
                row.createCell(9).setCellValue(m.getObservaciones() != null ? m.getObservaciones() : "");
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generando kardex Excel: " + e.getMessage());
        }
    }
}
