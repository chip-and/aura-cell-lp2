package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Comprobante;
import com.softwareventas.api.modelo.DetalleNotaDebito;
import com.softwareventas.api.modelo.NotaDebito;
import com.softwareventas.api.repositorio.ComprobanteRepository;
import com.softwareventas.api.repositorio.NotaDebitoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class NotaDebitoService {
    private static final BigDecimal TASA_IGV = new BigDecimal("0.18");
    private final NotaDebitoRepository notaRepository;
    private final ComprobanteRepository comprobanteRepository;

    public NotaDebitoService(NotaDebitoRepository notaRepository, ComprobanteRepository comprobanteRepository) {
        this.notaRepository = notaRepository;
        this.comprobanteRepository = comprobanteRepository;
    }

    @Transactional(readOnly = true)
    public List<NotaDebito> listar() { return notaRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<NotaDebito> listarPorComprobante(Integer id) {
        return notaRepository.findByIdComprobanteOrigenOrderByFechaEmisionDesc(id);
    }

    @Transactional
    public NotaDebito crear(String serie, String numero, Integer idComprobante, String motivo,
                            String moneda, List<DetalleInput> items) {
        Comprobante origen = comprobanteRepository.findById(idComprobante)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el comprobante de origen"));
        if (!Boolean.TRUE.equals(origen.getEstado())) {
            throw new IllegalArgumentException("El comprobante de origen está anulado");
        }
        if (notaRepository.existsBySerieAndNumero(serie, numero)) {
            throw new IllegalArgumentException("Ya existe una nota con esa serie y número");
        }

        NotaDebito nota = new NotaDebito();
        nota.setSerie(serie.trim().toUpperCase());
        nota.setNumero(numero.trim());
        nota.setIdComprobanteOrigen(idComprobante);
        nota.setMotivo(motivo.trim());
        nota.setMoneda(moneda.trim().toUpperCase());
        BigDecimal subtotal = BigDecimal.ZERO;
        for (DetalleInput item : items) {
            BigDecimal linea = item.precioUnitario().multiply(BigDecimal.valueOf(item.cantidad())).setScale(2, RoundingMode.HALF_UP);
            DetalleNotaDebito detalle = new DetalleNotaDebito();
            detalle.setNotaDebito(nota);
            detalle.setDescripcion(item.descripcion().trim());
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(item.precioUnitario().setScale(2, RoundingMode.HALF_UP));
            detalle.setSubtotal(linea);
            nota.getDetalles().add(detalle);
            subtotal = subtotal.add(linea);
        }
        BigDecimal igv = subtotal.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        nota.setSubtotal(subtotal);
        nota.setIgv(igv);
        nota.setImporteTotal(subtotal.add(igv));
        return notaRepository.save(nota);
    }

    @Transactional
    public void anular(Integer id) {
        NotaDebito nota = notaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Nota de débito no encontrada"));
        if (Boolean.TRUE.equals(nota.getEstado())) {
            nota.setEstado(false);
            notaRepository.save(nota);
        }
    }

    public record DetalleInput(String descripcion, Integer cantidad, BigDecimal precioUnitario) {}
}
