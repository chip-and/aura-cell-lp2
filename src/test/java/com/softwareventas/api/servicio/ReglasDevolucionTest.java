package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.DevolucionRequest;
import com.softwareventas.api.modelo.DetalleVenta;
import com.softwareventas.api.modelo.Producto;
import com.softwareventas.api.modelo.Venta;
import com.softwareventas.api.repositorio.ComprobanteRepository;
import com.softwareventas.api.repositorio.DetalleDevolucionRepository;
import com.softwareventas.api.repositorio.DetalleVentaRepository;
import com.softwareventas.api.repositorio.DevolucionRepository;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.ProductoRepository;
import com.softwareventas.api.repositorio.VentaRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReglasDevolucionTest {

    @Mock private ComprobanteRepository comprobanteRepository;
    @Mock private DetalleVentaRepository detalleVentaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private VentaRepository ventaRepository;
    @Mock private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock private DevolucionRepository devolucionRepository;
    @Mock private DetalleDevolucionRepository detalleDevolucionRepository;
    @Mock private AuditoriaService auditoriaService;
    @Mock private NotificacionService notificacionService;
    @Mock private CajaService cajaService;

    @InjectMocks private VentaService service;

    @Test
    void rechazaDevolucionDespuesDeLosCincoDias() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        Venta venta = ventaConFecha(hoy.minusDays(6));
        when(ventaRepository.findLockedById(venta.getIdventa())).thenReturn(Optional.of(venta));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.registrarDevolucion(venta.getIdventa(), request()));

        assertEquals("Las devoluciones solo se aceptan hasta 5 días calendario después de la fecha de venta.", error.getMessage());
        verify(detalleVentaRepository, never()).findByIdcomprobante(any());
        verify(devolucionRepository, never()).save(any());
    }

    @Test
    void permiteDevolucionEnElQuintoDiaCalendario() {
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Lima"));
        Venta venta = ventaConFecha(hoy.minusDays(5));
        DetalleVenta detalle = new DetalleVenta();
        detalle.setIddetalle(12);
        detalle.setIdcomprobante(42);
        detalle.setIdproducto(8);
        detalle.setCantidad(1);
        detalle.setPrecioUnitario(new BigDecimal("10.00"));
        detalle.setSubtotal(new BigDecimal("10.00"));
        Producto producto = new Producto();
        producto.setIdproducto(8);
        producto.setCantidadTotal(2d);

        when(ventaRepository.findLockedById(venta.getIdventa())).thenReturn(Optional.of(venta));
        when(detalleVentaRepository.findByIdcomprobante(42)).thenReturn(List.of(detalle));
        when(devolucionRepository.findByIdVentaOrderByFechaDesc(venta.getIdventa())).thenReturn(List.of());
        when(detalleDevolucionRepository.cantidadDevuelta(12)).thenReturn(0);
        when(productoRepository.findLockedById(8)).thenReturn(Optional.of(producto));
        when(devolucionRepository.save(any())).thenAnswer(invocation -> {
            var devolucion = invocation.<com.softwareventas.api.modelo.Devolucion>getArgument(0);
            return devolucion;
        });

        service.registrarDevolucion(venta.getIdventa(), request());

        verify(devolucionRepository).save(any());
        assertEquals(3d, producto.getCantidadTotal(), 0.0001d);
    }

    private Venta ventaConFecha(LocalDate fecha) {
        Venta venta = new Venta();
        venta.setIdventa(7);
        venta.setIdcomprobante(42);
        venta.setEstado(true);
        venta.setFecha(Timestamp.valueOf(fecha.atTime(12, 0)));
        venta.setTotal(new BigDecimal("10.00"));
        return venta;
    }

    private DevolucionRequest request() {
        return new DevolucionRequest("Defecto de fábrica", null,
                List.of(new DevolucionRequest.Item(12, 1)));
    }
}
