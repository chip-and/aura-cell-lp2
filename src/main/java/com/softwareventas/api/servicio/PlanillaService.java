package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.PlanillaDtos;
import com.softwareventas.api.modelo.*;
import com.softwareventas.api.repositorio.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class PlanillaService {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private final PlanillaRepository planillas;
    private final DetallePlanillaRepository detalles;
    private final ConceptoDetallePlanillaRepository conceptos;
    private final PagoPlanillaRepository pagos;
    private final TrabajadorRepository trabajadores;
    private final HistorialSueldoTrabajadorRepository historialSueldos;
    private final UsuarioRepository usuarios;

    public PlanillaService(PlanillaRepository planillas, DetallePlanillaRepository detalles,
                           ConceptoDetallePlanillaRepository conceptos,
                           PagoPlanillaRepository pagos, TrabajadorRepository trabajadores,
                           HistorialSueldoTrabajadorRepository historialSueldos,
                           UsuarioRepository usuarios) {
        this.planillas = planillas;
        this.detalles = detalles;
        this.conceptos = conceptos;
        this.pagos = pagos;
        this.trabajadores = trabajadores;
        this.historialSueldos = historialSueldos;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<PlanillaDtos.PlanillaDto> listar() {
        return planillas.findAllByOrderByPeriodoAnioDescPeriodoMesDesc().stream().map(p -> convertir(p, false)).toList();
    }

    @Transactional(readOnly = true)
    public PlanillaDtos.PlanillaDto obtener(Integer id) {
        return convertir(buscarPlanilla(id), true);
    }

    @Transactional
    public PlanillaDtos.PlanillaDto crear(PlanillaDtos.CrearPlanillaRequest request, String username) {
        if (planillas.existsByPeriodoAnioAndPeriodoMes(request.anio(), request.mes())) {
            throw new IllegalArgumentException("Ya existe una planilla para ese mes.");
        }
        LocalDate cierrePeriodo = YearMonth.of(request.anio(), request.mes()).atEndOfMonth();
        List<Trabajador> activos = trabajadores.findByActivoTrue().stream()
            .filter(trabajador -> !trabajador.getFechaContratacion().isAfter(cierrePeriodo)).toList();
        if (activos.isEmpty()) throw new IllegalArgumentException("Registra al menos un trabajador activo antes de generar una planilla.");

        Planilla planilla = new Planilla();
        planilla.setPeriodoAnio(request.anio());
        planilla.setPeriodoMes(request.mes());
        planilla.setEstado(Planilla.Estado.BORRADOR);
        planilla.setObservaciones(limpiar(request.observaciones()));
        planilla.setCreador(buscarUsuario(username));
        planilla = planillas.save(planilla);

        for (Trabajador trabajador : activos) {
            Persona persona = trabajador.getPersona();
            DetallePlanilla detalle = new DetallePlanilla();
            detalle.setPlanilla(planilla);
            detalle.setTrabajador(trabajador);
            detalle.setNombreTrabajador((persona.getNombre() + " " + persona.getApellido()).trim());
            detalle.setDocumentoTrabajador(persona.getDocumentos());
            detalle.setCargo(trabajador.getCargo());
            BigDecimal sueldoPeriodo = historialSueldos
                .findTopByTrabajador_IdTrabajadorAndFechaVigenciaLessThanEqualOrderByFechaVigenciaDesc(trabajador.getIdTrabajador(), cierrePeriodo)
                .map(HistorialSueldoTrabajador::getSueldo).orElse(trabajador.getSueldo());
            detalle.setSueldoBase(monto(sueldoPeriodo));
            detalle.setBonificaciones(ZERO);
            detalle.setDescuentos(ZERO);
            detalle.setNetoPagar(monto(sueldoPeriodo));
            detalle.setMontoPagado(ZERO);
            detalles.save(detalle);
        }
        recalcular(planilla);
        return convertir(planilla, true);
    }

    @Transactional
    public PlanillaDtos.PlanillaDto actualizarDetalle(Integer idPlanilla, Integer idDetalle,
                                                        PlanillaDtos.ActualizarDetalleRequest request) {
        Planilla planilla = buscarPlanilla(idPlanilla);
        exigirEstado(planilla, Planilla.Estado.BORRADOR, "Solo se pueden editar conceptos mientras la planilla está en borrador.");
        DetallePlanilla detalle = detalles.findByIdDetallePlanillaAndPlanilla_IdPlanilla(idDetalle, idPlanilla)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró al trabajador en esta planilla."));
        BigDecimal bono = monto(request.bonificaciones());
        BigDecimal descuento = monto(request.descuentos());
        BigDecimal neto = monto(detalle.getSueldoBase().add(bono).subtract(descuento));
        if (neto.signum() < 0) throw new IllegalArgumentException("Los descuentos no pueden superar el sueldo y las bonificaciones.");
        detalle.setBonificaciones(bono);
        detalle.setDescuentos(descuento);
        detalle.setNetoPagar(neto);
        detalle.setObservaciones(limpiar(request.observaciones()));
        reemplazarConceptos(detalle, java.util.Arrays.asList(
            crearConcepto(ConceptoDetallePlanilla.Tipo.BONIFICACION, "Bonificaciones", bono),
            crearConcepto(ConceptoDetallePlanilla.Tipo.DESCUENTO, "Descuentos", descuento)
        ));
        detalles.save(detalle);
        recalcular(planilla);
        return convertir(planilla, true);
    }

    @Transactional
    public PlanillaDtos.PlanillaDto actualizarConceptos(Integer idPlanilla, Integer idDetalle,
                                                        PlanillaDtos.ActualizarConceptosRequest request) {
        Planilla planilla = buscarPlanilla(idPlanilla);
        exigirEstado(planilla, Planilla.Estado.BORRADOR, "Solo se pueden editar conceptos mientras la planilla está en borrador.");
        DetallePlanilla detalle = detalles.findByIdDetallePlanillaAndPlanilla_IdPlanilla(idDetalle, idPlanilla)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró al trabajador en esta planilla."));
        if (request.conceptos() == null) throw new IllegalArgumentException("Envía la lista de conceptos, aunque esté vacía.");
        if (request.conceptos().size() > 50) throw new IllegalArgumentException("Puedes registrar hasta 50 conceptos por trabajador.");

        BigDecimal bonos = ZERO;
        BigDecimal descuentosTotal = ZERO;
        List<ConceptoDetallePlanilla> nuevos = new java.util.ArrayList<>();
        for (PlanillaDtos.ConceptoRequest item : request.conceptos()) {
            if (item == null || item.tipo() == null || item.monto() == null || item.monto().signum() <= 0
                || item.descripcion() == null || item.descripcion().trim().length() < 2) {
                throw new IllegalArgumentException("Cada concepto requiere tipo, descripción y un importe mayor que cero.");
            }
            ConceptoDetallePlanilla concepto = crearConcepto(item.tipo(), item.descripcion(), monto(item.monto()));
            nuevos.add(concepto);
            if (item.tipo() == ConceptoDetallePlanilla.Tipo.BONIFICACION) bonos = bonos.add(concepto.getMonto());
            else descuentosTotal = descuentosTotal.add(concepto.getMonto());
        }
        actualizarTotalesConcepto(planilla, detalle, bonos, descuentosTotal, nuevos, request.observaciones());
        return convertir(planilla, true);
    }

    private void actualizarTotalesConcepto(Planilla planilla, DetallePlanilla detalle, BigDecimal bonos,
                                            BigDecimal descuentosTotal, List<ConceptoDetallePlanilla> nuevos,
                                            String observaciones) {
        BigDecimal neto = monto(detalle.getSueldoBase().add(bonos).subtract(descuentosTotal));
        if (neto.signum() < 0) throw new IllegalArgumentException("Los descuentos no pueden superar el sueldo y las bonificaciones.");
        detalle.setBonificaciones(monto(bonos));
        detalle.setDescuentos(monto(descuentosTotal));
        detalle.setNetoPagar(neto);
        detalle.setObservaciones(limpiar(observaciones));
        reemplazarConceptos(detalle, nuevos);
        detalles.save(detalle);
        recalcular(planilla);
    }

    private ConceptoDetallePlanilla crearConcepto(ConceptoDetallePlanilla.Tipo tipo, String descripcion, BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) return null;
        ConceptoDetallePlanilla concepto = new ConceptoDetallePlanilla();
        concepto.setTipo(tipo);
        concepto.setDescripcion(descripcion.trim());
        concepto.setMonto(monto(monto));
        return concepto;
    }

    private void reemplazarConceptos(DetallePlanilla detalle, List<ConceptoDetallePlanilla> nuevos) {
        conceptos.deleteByDetalle_IdDetallePlanilla(detalle.getIdDetallePlanilla());
        List<ConceptoDetallePlanilla> validos = nuevos.stream().filter(java.util.Objects::nonNull).toList();
        validos.forEach(concepto -> concepto.setDetalle(detalle));
        conceptos.saveAll(validos);
    }

    @Transactional
    public PlanillaDtos.PlanillaDto aprobar(Integer idPlanilla, String username) {
        Planilla planilla = buscarPlanilla(idPlanilla);
        exigirEstado(planilla, Planilla.Estado.BORRADOR, "Solo se puede aprobar una planilla en borrador.");
        if (detalles.findByPlanilla_IdPlanillaOrderByNombreTrabajadorAsc(idPlanilla).isEmpty()) {
            throw new IllegalArgumentException("La planilla no contiene trabajadores.");
        }
        recalcular(planilla);
        planilla.setEstado(Planilla.Estado.APROBADA);
        planilla.setAprobador(buscarUsuario(username));
        planilla.setFechaAprobacion(LocalDateTime.now());
        planillas.save(planilla);
        return convertir(planilla, true);
    }

    @Transactional
    public PlanillaDtos.PlanillaDto registrarPago(Integer idPlanilla, PlanillaDtos.RegistrarPagoRequest request, String username) {
        Planilla planilla = buscarPlanilla(idPlanilla);
        if (planilla.getEstado() != Planilla.Estado.APROBADA && planilla.getEstado() != Planilla.Estado.EN_PAGO) {
            throw new IllegalArgumentException("Aprueba la planilla antes de registrar pagos.");
        }
        if (request.metodoPago() == null) throw new IllegalArgumentException("Selecciona el método de pago.");
        DetallePlanilla detalle = detalles.findByIdDetallePlanillaAndPlanilla_IdPlanilla(request.idDetallePlanilla(), idPlanilla)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró al trabajador en esta planilla."));
        BigDecimal importe = monto(request.monto());
        BigDecimal pendiente = monto(detalle.getNetoPagar().subtract(detalle.getMontoPagado()));
        if (importe.compareTo(pendiente) > 0) throw new IllegalArgumentException("El pago supera el saldo pendiente de " + pendiente + ".");

        PagoPlanilla pago = new PagoPlanilla();
        pago.setDetalle(detalle);
        pago.setUsuarioRegistra(buscarUsuario(username));
        pago.setFechaPago(request.fechaPago() == null ? LocalDateTime.now() : request.fechaPago());
        pago.setMonto(importe);
        pago.setMetodoPago(request.metodoPago());
        pago.setReferencia(limpiar(request.referencia()));
        pago.setObservaciones(limpiar(request.observaciones()));
        pagos.save(pago);

        detalle.setMontoPagado(monto(detalle.getMontoPagado().add(importe)));
        detalles.save(detalle);
        recalcular(planilla);
        boolean todosPagados = detalles.findByPlanilla_IdPlanillaOrderByNombreTrabajadorAsc(idPlanilla).stream()
            .allMatch(d -> d.getMontoPagado().compareTo(d.getNetoPagar()) >= 0);
        planilla.setEstado(todosPagados ? Planilla.Estado.PAGADA : Planilla.Estado.EN_PAGO);
        if (todosPagados) planilla.setFechaPagoCompleto(LocalDateTime.now());
        planillas.save(planilla);
        return convertir(planilla, true);
    }

    private Planilla buscarPlanilla(Integer id) {
        return planillas.findById(id).orElseThrow(() -> new EntityNotFoundException("No se encontró la planilla."));
    }

    private Usuario buscarUsuario(String username) {
        return usuarios.findByUsername(username).orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario autenticado."));
    }

    private void exigirEstado(Planilla p, Planilla.Estado estado, String mensaje) {
        if (p.getEstado() != estado) throw new IllegalArgumentException(mensaje);
    }

    private void recalcular(Planilla planilla) {
        List<DetallePlanilla> filas = detalles.findByPlanilla_IdPlanillaOrderByNombreTrabajadorAsc(planilla.getIdPlanilla());
        planilla.setTotalSueldoBase(sumar(filas, DetallePlanilla::getSueldoBase));
        planilla.setTotalBonificaciones(sumar(filas, DetallePlanilla::getBonificaciones));
        planilla.setTotalDescuentos(sumar(filas, DetallePlanilla::getDescuentos));
        planilla.setTotalNeto(sumar(filas, DetallePlanilla::getNetoPagar));
        planillas.save(planilla);
    }

    private BigDecimal sumar(List<DetallePlanilla> filas, java.util.function.Function<DetallePlanilla, BigDecimal> campo) {
        return filas.stream().map(f -> campo.apply(f)).reduce(ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal monto(BigDecimal value) { return value == null ? ZERO : value.setScale(2, RoundingMode.HALF_UP); }
    private String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    private PlanillaDtos.PlanillaDto convertir(Planilla planilla, boolean conDetalles) {
        List<DetallePlanilla> rows = detalles.findByPlanilla_IdPlanillaOrderByNombreTrabajadorAsc(planilla.getIdPlanilla());
        BigDecimal pagado = rows.stream().map(DetallePlanilla::getMontoPagado).reduce(ZERO, BigDecimal::add);
        BigDecimal saldo = monto(planilla.getTotalNeto().subtract(pagado));
        List<PlanillaDtos.DetalleDto> detalleDtos = conDetalles ? rows.stream().map(d -> {
            List<PlanillaDtos.PagoDto> pagosDto = pagos.findByDetalle_IdDetallePlanillaOrderByFechaPagoDesc(d.getIdDetallePlanilla()).stream()
                .map(p -> new PlanillaDtos.PagoDto(p.getIdPagoPlanilla(), p.getFechaPago(), p.getMonto(), p.getMetodoPago().name(), p.getReferencia(), p.getObservaciones(), p.getUsuarioRegistra().getUsername())).toList();
            return new PlanillaDtos.DetalleDto(d.getIdDetallePlanilla(), d.getTrabajador().getIdTrabajador(), d.getNombreTrabajador(),
                d.getDocumentoTrabajador(), d.getCargo(), d.getSueldoBase(), d.getBonificaciones(), d.getDescuentos(),
                d.getNetoPagar(), d.getMontoPagado(), monto(d.getNetoPagar().subtract(d.getMontoPagado())), d.getObservaciones(), pagosDto,
                conceptos.findByDetalle_IdDetallePlanillaOrderByIdConceptoDetallePlanillaAsc(d.getIdDetallePlanilla()).stream()
                    .map(c -> new PlanillaDtos.ConceptoDto(c.getIdConceptoDetallePlanilla(), c.getTipo().name(), c.getDescripcion(), c.getMonto())).toList());
        }).toList() : List.of();
        return new PlanillaDtos.PlanillaDto(planilla.getIdPlanilla(), planilla.getPeriodoAnio(), planilla.getPeriodoMes(),
            planilla.getEstado().name(), planilla.getTotalSueldoBase(), planilla.getTotalBonificaciones(), planilla.getTotalDescuentos(),
            planilla.getTotalNeto(), pagado, saldo, rows.size(), planilla.getObservaciones(), planilla.getFechaCreacion(),
            planilla.getFechaAprobacion(), planilla.getFechaPagoCompleto(), planilla.getCreador().getUsername(),
            planilla.getAprobador() == null ? null : planilla.getAprobador().getUsername(), detalleDtos);
    }
}
