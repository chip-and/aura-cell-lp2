package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.CajaDtos;
import com.softwareventas.api.modelo.*;
import com.softwareventas.api.repositorio.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CajaService {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private final CajaTurnoRepository turnos;
    private final MovimientoCajaRepository movimientos;
    private final CierreCajaMonedaRepository cierres;
    private final UsuarioRepository usuarios;
    private final AuditoriaService auditoria;

    public CajaService(CajaTurnoRepository turnos, MovimientoCajaRepository movimientos,
                       CierreCajaMonedaRepository cierres, UsuarioRepository usuarios,
                       AuditoriaService auditoria) {
        this.turnos = turnos;
        this.movimientos = movimientos;
        this.cierres = cierres;
        this.usuarios = usuarios;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public CajaDtos.CajaDto obtenerAbierta() {
        return turnos.findFirstByEstadoOrderByFechaAperturaDesc(CajaTurno.Estado.ABIERTA)
            .map(turno -> convertir(turno, true)).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<CajaDtos.CajaDto> listar() {
        return turnos.findTop30ByOrderByFechaAperturaDesc().stream().map(turno -> convertir(turno, false)).toList();
    }

    @Transactional(readOnly = true)
    public CajaDtos.CajaDto obtener(Integer id) {
        return convertir(turnos.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontró el turno de caja.")), true);
    }

    @Transactional
    public CajaDtos.CajaDto abrir(CajaDtos.AperturaRequest request, String username) {
        if (turnos.findFirstByEstadoOrderByFechaAperturaDesc(CajaTurno.Estado.ABIERTA).isPresent()) {
            throw new IllegalArgumentException("Ya existe un turno de caja abierto. Ciérralo antes de abrir otro.");
        }
        BigDecimal pen = monto(request.fondoPen());
        BigDecimal usd = monto(request.fondoUsd());
        if (pen.signum() < 0 || usd.signum() < 0) throw new IllegalArgumentException("Los fondos iniciales no pueden ser negativos.");
        CajaTurno turno = new CajaTurno();
        turno.setUsuarioApertura(usuario(username));
        turno.setObservacionesApertura(limpiar(request.observaciones()));
        turno = turnos.saveAndFlush(turno);
        if (pen.signum() > 0) guardar(turno, turno.getUsuarioApertura(), MovimientoCaja.Tipo.INGRESO,
            MovimientoCaja.Origen.APERTURA, MovimientoCaja.MetodoPago.EFECTIVO, "PEN", pen, "Fondo de apertura en soles", null);
        if (usd.signum() > 0) guardar(turno, turno.getUsuarioApertura(), MovimientoCaja.Tipo.INGRESO,
            MovimientoCaja.Origen.APERTURA, MovimientoCaja.MetodoPago.EFECTIVO, "USD", usd, "Fondo de apertura en dólares", null);
        auditoria.registrar("ABRIR", "CAJA", turno.getIdCajaTurno(), "Turno de caja abierto.");
        return convertir(turno, true);
    }

    @Transactional
    public CajaDtos.CajaDto registrarMovimiento(CajaDtos.MovimientoRequest request, String username) {
        validarMoneda(request.moneda());
        CajaTurno turno = abiertaBloqueada();
        BigDecimal importe = monto(request.monto());
        if (request.tipo() == MovimientoCaja.Tipo.EGRESO && request.metodoPago() == MovimientoCaja.MetodoPago.EFECTIVO) {
            BigDecimal disponible = saldoEfectivo(turno.getIdCajaTurno(), request.moneda());
            if (importe.compareTo(disponible) > 0) throw new IllegalArgumentException("El egreso supera el efectivo disponible (" + request.moneda() + " " + disponible + ").");
        }
        MovimientoCaja movimiento = guardar(turno, usuario(username), request.tipo(), MovimientoCaja.Origen.MANUAL,
            request.metodoPago(), request.moneda(), importe, request.concepto().trim(), null);
        auditoria.registrar("REGISTRAR_" + request.tipo().name(), "CAJA", turno.getIdCajaTurno(),
            "Movimiento #" + movimiento.getIdMovimientoCaja() + " · " + request.moneda() + " " + importe + " · " + request.concepto().trim());
        return convertir(turno, true);
    }

    @Transactional
    public CajaDtos.CajaDto cerrar(CajaDtos.CierreRequest request, String username, boolean administrador) {
        CajaTurno turno = abiertaBloqueada();
        if (!administrador && !turno.getUsuarioApertura().getUsername().equals(username)) {
            throw new SecurityException("Solo quien abrió la caja o un administrador puede cerrarla.");
        }
        Map<String, BigDecimal> conteos = Map.of("PEN", monto(request.contadoPen()), "USD", monto(request.contadoUsd()));
        Map<String, BigDecimal> esperados = resumen(turno.getIdCajaTurno()).stream()
            .collect(Collectors.toMap(CajaDtos.SaldoMonedaDto::moneda, CajaDtos.SaldoMonedaDto::efectivoEsperado));
        List<CierreCajaMoneda> filas = new ArrayList<>();
        for (String moneda : List.of("PEN", "USD")) {
            BigDecimal esperado = monto(esperados.get(moneda));
            BigDecimal contado = conteos.get(moneda);
            CierreCajaMoneda cierre = new CierreCajaMoneda();
            cierre.setTurno(turno);
            cierre.setMoneda(moneda);
            cierre.setEfectivoEsperado(esperado);
            cierre.setEfectivoContado(contado);
            cierre.setDiferencia(monto(contado.subtract(esperado)));
            filas.add(cierre);
        }
        cierres.saveAll(filas);
        turno.setEstado(CajaTurno.Estado.CERRADA);
        turno.setFechaCierre(LocalDateTime.now());
        turno.setUsuarioCierre(usuario(username));
        turno.setObservacionesCierre(limpiar(request.observaciones()));
        turnos.save(turno);
        auditoria.registrar("CERRAR", "CAJA", turno.getIdCajaTurno(), "Turno cerrado con conteo de efectivo en PEN y USD.");
        return convertir(turno, true);
    }

    @Transactional
    public void registrarVenta(Integer idVenta, BigDecimal total, String moneda,
                               MovimientoCaja.MetodoPago metodoPago, String username) {
        validarMoneda(moneda);
        if (movimientos.existsByIdVenta(idVenta)) throw new IllegalArgumentException("La venta ya tiene un movimiento de caja registrado.");
        CajaTurno turno = abiertaBloqueada();
        guardar(turno, usuario(username), MovimientoCaja.Tipo.INGRESO, MovimientoCaja.Origen.VENTA,
            metodoPago, moneda, monto(total), "Venta #" + idVenta, idVenta);
    }

    @Transactional
    public void registrarDevolucion(Integer idDevolucion, BigDecimal importe, String moneda,
                                    MovimientoCaja.MetodoPago metodoPago, String username) {
        validarMoneda(moneda);
        BigDecimal reembolso = monto(importe);
        if (reembolso.signum() <= 0) return;
        if (movimientos.existsByIdDevolucion(idDevolucion)) {
            throw new IllegalArgumentException("La devolución ya tiene un reembolso registrado en caja.");
        }
        CajaTurno turno = abiertaBloqueada();
        validarEfectivoDisponible(turno, metodoPago, moneda, reembolso);
        MovimientoCaja movimiento = guardarVinculado(turno, usuario(username), MovimientoCaja.Tipo.EGRESO,
            MovimientoCaja.Origen.DEVOLUCION, metodoPago, moneda, reembolso,
            "Reembolso por devolución #" + idDevolucion, null, idDevolucion, null);
        auditoria.registrar("REEMBOLSO", "CAJA", turno.getIdCajaTurno(),
            "Movimiento #" + movimiento.getIdMovimientoCaja() + " · devolución #" + idDevolucion
                + " · " + moneda + " " + reembolso + " · " + metodoPago.name());
    }

    @Transactional
    public void registrarAnulacion(Integer idVenta, BigDecimal importePendiente, String moneda, String username) {
        BigDecimal reembolso = monto(importePendiente);
        if (reembolso.signum() <= 0) return;
        MovimientoCaja ingresoOriginal = movimientos.findByIdVenta(idVenta).orElse(null);
        // Las ventas anteriores al control de caja no tienen medio de pago verificable.
        if (ingresoOriginal == null) return;
        if (movimientos.existsByIdMovimientoReversado(ingresoOriginal.getIdMovimientoCaja())) {
            throw new IllegalArgumentException("El movimiento de caja de esta venta ya fue revertido.");
        }
        validarMoneda(moneda);
        CajaTurno turno = abiertaBloqueada();
        validarEfectivoDisponible(turno, ingresoOriginal.getMetodoPago(), moneda, reembolso);
        MovimientoCaja movimiento = guardarVinculado(turno, usuario(username), MovimientoCaja.Tipo.EGRESO,
            MovimientoCaja.Origen.ANULACION, ingresoOriginal.getMetodoPago(), moneda, reembolso,
            "Reembolso por anulación de venta #" + idVenta, null, null, ingresoOriginal.getIdMovimientoCaja());
        auditoria.registrar("REEMBOLSO_ANULACION", "CAJA", turno.getIdCajaTurno(),
            "Movimiento #" + movimiento.getIdMovimientoCaja() + " · venta #" + idVenta
                + " · " + moneda + " " + reembolso + " · " + ingresoOriginal.getMetodoPago().name());
    }

    private void validarEfectivoDisponible(CajaTurno turno, MovimientoCaja.MetodoPago metodo,
                                           String moneda, BigDecimal importe) {
        if (metodo == MovimientoCaja.MetodoPago.EFECTIVO) {
            BigDecimal disponible = saldoEfectivo(turno.getIdCajaTurno(), moneda);
            if (importe.compareTo(disponible) > 0) {
                throw new IllegalArgumentException("El reembolso supera el efectivo disponible (" + moneda + " " + disponible + "). Registra un ingreso de caja o usa otro medio de reembolso.");
            }
        }
    }

    private CajaTurno abiertaBloqueada() {
        return turnos.buscarPorEstadoBloqueado(CajaTurno.Estado.ABIERTA)
            .orElseThrow(() -> new IllegalArgumentException("No hay un turno abierto. Abre la caja antes de registrar movimientos o ventas."));
    }

    private MovimientoCaja guardar(CajaTurno turno, Usuario usuario, MovimientoCaja.Tipo tipo,
                                   MovimientoCaja.Origen origen, MovimientoCaja.MetodoPago metodo,
                                   String moneda, BigDecimal importe, String concepto, Integer idVenta) {
        return guardarVinculado(turno, usuario, tipo, origen, metodo, moneda, importe, concepto,
            idVenta, null, null);
    }

    private MovimientoCaja guardarVinculado(CajaTurno turno, Usuario usuario, MovimientoCaja.Tipo tipo,
                                             MovimientoCaja.Origen origen, MovimientoCaja.MetodoPago metodo,
                                             String moneda, BigDecimal importe, String concepto, Integer idVenta,
                                             Integer idDevolucion, Long idMovimientoReversado) {
        MovimientoCaja movimiento = new MovimientoCaja();
        movimiento.setTurno(turno);
        movimiento.setUsuario(usuario);
        movimiento.setTipo(tipo);
        movimiento.setOrigen(origen);
        movimiento.setMetodoPago(metodo);
        movimiento.setMoneda(moneda);
        movimiento.setMonto(importe);
        movimiento.setConcepto(concepto);
        movimiento.setIdVenta(idVenta);
        movimiento.setIdDevolucion(idDevolucion);
        movimiento.setIdMovimientoReversado(idMovimientoReversado);
        return movimientos.save(movimiento);
    }

    private BigDecimal saldoEfectivo(Integer idTurno, String moneda) {
        return resumen(idTurno).stream().filter(s -> s.moneda().equals(moneda))
            .map(CajaDtos.SaldoMonedaDto::efectivoEsperado).findFirst().orElse(ZERO);
    }

    private List<CajaDtos.SaldoMonedaDto> resumen(Integer idTurno) {
        Map<String, MovimientoCajaRepository.ResumenCaja> datos = movimientos.resumir(idTurno).stream()
            .collect(Collectors.toMap(MovimientoCajaRepository.ResumenCaja::getMoneda, Function.identity()));
        Map<String, CierreCajaMoneda> cerrados = cierres.findByTurno_IdCajaTurnoOrderByMonedaAsc(idTurno).stream()
            .collect(Collectors.toMap(CierreCajaMoneda::getMoneda, Function.identity()));
        return List.of("PEN", "USD").stream().map(moneda -> {
            MovimientoCajaRepository.ResumenCaja resumen = datos.get(moneda);
            BigDecimal ingresos = resumen == null ? ZERO : monto(resumen.getIngresos());
            BigDecimal egresos = resumen == null ? ZERO : monto(resumen.getEgresos());
            BigDecimal efectivo = resumen == null ? ZERO : monto(resumen.getEfectivoEsperado());
            CierreCajaMoneda cierre = cerrados.get(moneda);
            return new CajaDtos.SaldoMonedaDto(moneda, ingresos, egresos, monto(ingresos.subtract(egresos)), efectivo,
                cierre == null ? null : cierre.getEfectivoContado(), cierre == null ? null : cierre.getDiferencia());
        }).toList();
    }

    private CajaDtos.CajaDto convertir(CajaTurno turno, boolean incluirMovimientos) {
        List<CajaDtos.MovimientoDto> items = incluirMovimientos
            ? movimientos.findTop100ByTurno_IdCajaTurnoOrderByFechaRegistroDesc(turno.getIdCajaTurno()).stream()
                .map(m -> new CajaDtos.MovimientoDto(m.getIdMovimientoCaja(), m.getFechaRegistro(), m.getTipo().name(),
                    m.getOrigen().name(), m.getMetodoPago().name(), m.getMoneda(), m.getMonto(), m.getConcepto(),
                    m.getIdVenta(), m.getUsuario().getUsername())).toList()
            : List.of();
        return new CajaDtos.CajaDto(turno.getIdCajaTurno(), turno.getEstado().name(), turno.getFechaApertura(),
            turno.getFechaCierre(), turno.getUsuarioApertura().getUsername(),
            turno.getUsuarioCierre() == null ? null : turno.getUsuarioCierre().getUsername(),
            turno.getObservacionesApertura(), turno.getObservacionesCierre(), resumen(turno.getIdCajaTurno()), items);
    }

    private Usuario usuario(String username) {
        return usuarios.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario autenticado."));
    }
    private void validarMoneda(String moneda) {
        if (!List.of("PEN", "USD").contains(moneda)) throw new IllegalArgumentException("La moneda debe ser PEN o USD.");
    }
    private BigDecimal monto(BigDecimal valor) { return valor == null ? ZERO : valor.setScale(2, RoundingMode.HALF_UP); }
    private String limpiar(String valor) { return valor == null || valor.isBlank() ? null : valor.trim(); }
}
