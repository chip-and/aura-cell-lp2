package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.SolicitudReservaPublicaRequest;
import com.softwareventas.api.dto.ConfirmarPagoReservaRequest;
import com.softwareventas.api.dto.SolicitudPagoRequest;
import com.softwareventas.api.dto.ReportarPagoReservaRequest;
import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.modelo.MovimientoInventario;
import com.softwareventas.api.modelo.SolicitudReserva;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.CelularRepository;
import com.softwareventas.api.repositorio.MovimientoInventarioRepository;
import com.softwareventas.api.repositorio.SolicitudReservaRepository;
import com.softwareventas.api.evento.SolicitudReservaCreadaEvent;
import com.softwareventas.api.evento.SolicitudReservaPagoEvent;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class SolicitudReservaService {

    private static final String MENSAJE_RECIBIDA = "Recibimos tu solicitud. La tienda confirmará disponibilidad y se comunicará contigo.";
    private static final int MAX_SOLICITUDES_POR_TELEFONO = 5;
    private static final Set<SolicitudReserva.Estado> ESTADOS_PENDIENTES = Set.of(
            SolicitudReserva.Estado.PENDIENTE, SolicitudReserva.Estado.PENDIENTE_PAGO);

    private final SolicitudReservaRepository solicitudRepository;
    private final CelularRepository celularRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final NotificacionService notificacionService;
    private final ApplicationEventPublisher eventPublisher;

    public SolicitudReservaService(SolicitudReservaRepository solicitudRepository,
                                   CelularRepository celularRepository,
                                   MovimientoInventarioRepository movimientoInventarioRepository,
                                   NotificacionService notificacionService,
                                   ApplicationEventPublisher eventPublisher) {
        this.solicitudRepository = solicitudRepository;
        this.celularRepository = celularRepository;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
        this.notificacionService = notificacionService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<ProductoPublico> listarCatalogoPublico() {
        return celularRepository.listarCatalogoPublico().stream()
                .map(celular -> new ProductoPublico(
                        celular.getIdCelular(),
                        celular.getModelo(),
                        celular.getMarca() == null ? null : celular.getMarca().getNombre(),
                        celular.getDescripcion(),
                        celular.getPrecioVenta(),
                        celular.getImagenPrincipal(),
                        Boolean.TRUE.equals(celular.getDestacado()),
                        celular.getStock() != null && celular.getStock() > 0))
                .toList();
    }

    @Transactional
    public SolicitudRecibida crear(SolicitudReservaPublicaRequest request) {
        if (request.sitioWeb() != null && !request.sitioWeb().isBlank()) {
            return new SolicitudRecibida(MENSAJE_RECIBIDA, null, null, null);
        }

        String telefono = normalizarTelefono(request.telefono());
        if (telefono.replaceAll("\\D", "").length() < 7) {
            throw new IllegalArgumentException("Ingresa un teléfono válido para que podamos contactarte.");
        }
        LocalDateTime limiteSolicitudes = LocalDateTime.now().minusMinutes(15);
        if (solicitudRepository.countByTelefonoAndFechaSolicitudAfter(telefono, limiteSolicitudes)
                >= MAX_SOLICITUDES_POR_TELEFONO) {
            throw new LimiteSolicitudesException("Ya recibimos varias solicitudes de este teléfono. Intenta nuevamente más tarde.");
        }

        Celular celular = celularRepository.findLockedById(request.idCelular())
                .filter(item -> Boolean.TRUE.equals(item.getActivo()) && item.getStock() != null && item.getStock() > 0)
                .orElseThrow(() -> new ProductoNoDisponibleException("Este celular ya no está disponible para solicitar."));

        LocalDateTime ahora = LocalDateTime.now();
        long reservadas = solicitudRepository.cantidadReservadaActiva(celular.getIdCelular(), ESTADOS_PENDIENTES,
                SolicitudReserva.Estado.PAGO_REPORTADO, ahora);
        int disponiblesParaReserva = Math.max(0, celular.getStock() - Math.toIntExact(reservadas));
        if (disponiblesParaReserva < request.cantidad()) {
            throw new ProductoNoDisponibleException("La cantidad solicitada supera las unidades disponibles. Contacta a la tienda para confirmar.");
        }

        SolicitudReserva solicitud = new SolicitudReserva();
        solicitud.setCodigoSolicitud(generarCodigoSolicitud());
        solicitud.setNombreCliente(request.nombre().trim());
        solicitud.setTelefono(telefono);
        solicitud.setEmail(request.email() == null || request.email().isBlank()
                ? null : request.email().trim().toLowerCase(Locale.ROOT));
        solicitud.setCelular(celular);
        solicitud.setCantidad(request.cantidad());
        solicitud.setMontoEstimado(celular.getPrecioVenta().multiply(BigDecimal.valueOf(request.cantidad()))
                .setScale(2, RoundingMode.HALF_UP));
        solicitud.setMontoEsperado(solicitud.getMontoEstimado());
        solicitud.setComentario(request.comentario() == null || request.comentario().isBlank() ? null : request.comentario().trim());
        solicitud.setAceptaContacto(request.aceptaContacto());
        solicitud.setFechaExpiracion(ahora.plusHours(5));
        solicitud.setEstado(SolicitudReserva.Estado.PENDIENTE_PAGO);
        SolicitudReserva guardada = solicitudRepository.save(solicitud);

        String marca = celular.getMarca() == null ? "" : celular.getMarca().getNombre() + " ";
        String montoEstimado = "S/ " + guardada.getMontoEstimado().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String mensaje = guardada.getCodigoSolicitud() + " · " + guardada.getNombreCliente()
                + " · " + guardada.getTelefono() + " · " + marca + celular.getModelo()
                + " · " + request.cantidad() + " unidad(es) · " + montoEstimado
                + " · Reserva vigente hasta " + guardada.getFechaExpiracion().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + ". El cliente debe informar el pago y el área de ventas debe verificarlo.";
        notificacionService.registrarParaRoles(
                Set.of(Usuario.Rol.ADMIN, Usuario.Rol.VENDEDOR),
                "SOLICITUD_RESERVA",
                "Nueva reserva pendiente de pago",
                mensaje,
                "/ventas/reservas/index.html");

        eventPublisher.publishEvent(new SolicitudReservaCreadaEvent(
                guardada.getTelefono(), guardada.getEmail(), guardada.isAceptaContacto(), guardada.getNombreCliente(),
                guardada.getCodigoSolicitud(), marca + celular.getModelo(), guardada.getCantidad(), guardada.getMontoEstimado(),
                guardada.getFechaExpiracion()));

        return new SolicitudRecibida("Tu reserva está vigente por 5 horas. Elige un método de pago e informa la operación para que la tienda la verifique.",
                guardada.getCodigoSolicitud(), guardada.getMontoEsperado(), guardada.getFechaExpiracion());
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarSolicitudes() {
        return solicitudRepository.findTop200ByOrderByFechaSolicitudDesc().stream()
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public SolicitudResponse actualizarEstado(Integer id, SolicitudReserva.Estado estado) {
        if (estado == null || estado == SolicitudReserva.Estado.PENDIENTE
                || estado == SolicitudReserva.Estado.PENDIENTE_PAGO
                || estado == SolicitudReserva.Estado.PAGO_REPORTADO
                || estado == SolicitudReserva.Estado.PAGADA
                || estado == SolicitudReserva.Estado.VENCIDA) {
            throw new IllegalArgumentException("Selecciona un estado final válido.");
        }
        SolicitudReserva solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud de reserva no encontrada."));
        if (solicitud.getEstado() == estado) return convertir(solicitud);
        if (estado == SolicitudReserva.Estado.RECHAZADA) {
            if (solicitud.getEstado() != SolicitudReserva.Estado.PENDIENTE
                    && solicitud.getEstado() != SolicitudReserva.Estado.PENDIENTE_PAGO
                    && solicitud.getEstado() != SolicitudReserva.Estado.PAGO_REPORTADO)
                throw new IllegalStateException("Un pago verificado no puede rechazarse desde esta bandeja; gestiona la devolución como una operación aparte.");
            solicitud.setEstado(estado);
            return convertir(solicitudRepository.save(solicitud));
        }
        if (estado == SolicitudReserva.Estado.REGISTRADA) {
            if (solicitud.getEstado() != SolicitudReserva.Estado.PAGADA)
                throw new IllegalStateException("Verifica el pago antes de registrar el pedido.");
            solicitud.setEstado(estado);
            return convertir(solicitudRepository.save(solicitud));
        }
        throw new IllegalArgumentException("No puedes aplicar ese estado a la solicitud.");
    }

    @Transactional
    public SolicitudResponse solicitarPago(Integer id, SolicitudPagoRequest request) {
        if (request == null || request.montoEsperado() == null || request.montoEsperado().signum() <= 0)
            throw new IllegalArgumentException("El monto acordado debe ser mayor que cero.");
        SolicitudReserva solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud de reserva no encontrada."));
        if (solicitud.getEstado() != SolicitudReserva.Estado.PENDIENTE)
            throw new IllegalStateException("Solo puedes solicitar el pago de una solicitud pendiente.");
        solicitud.setMontoEsperado(request.montoEsperado().setScale(2, RoundingMode.HALF_UP));
        solicitud.setEstado(SolicitudReserva.Estado.PENDIENTE_PAGO);
        return convertir(solicitudRepository.save(solicitud));
    }

    @Transactional
    public SolicitudResponse confirmarPago(Integer id, ConfirmarPagoReservaRequest request, String usuario) {
        if (request == null || request.metodoPago() == null || request.montoPagado() == null
                || request.referenciaPago() == null || request.referenciaPago().isBlank())
            throw new IllegalArgumentException("Completa el método, monto y referencia del pago.");
        SolicitudReserva solicitud = solicitudRepository.findLockedById(id)
                .orElseThrow(() -> new EntityNotFoundException("Solicitud de reserva no encontrada."));
        if (solicitud.getEstado() != SolicitudReserva.Estado.PAGO_REPORTADO)
            throw new IllegalStateException("El cliente todavía no informó el pago de esta reserva.");
        if (!request.pagoVerificado())
            throw new IllegalArgumentException("Confirma que verificaste el abono en la cuenta o terminal oficial.");
        if (solicitud.getMontoEsperado() == null
                || request.montoPagado().compareTo(solicitud.getMontoEsperado()) != 0)
            throw new IllegalArgumentException("El monto recibido debe coincidir exactamente con el monto acordado.");
        if (solicitud.getFechaPagoReportado() == null || solicitud.getFechaExpiracion() == null
                || solicitud.getFechaPagoReportado().isAfter(solicitud.getFechaExpiracion()))
            throw new IllegalStateException("El cliente informó el pago después del vencimiento de la reserva.");
        if (usuario == null || usuario.isBlank())
            throw new IllegalArgumentException("No se pudo identificar al usuario que verifica el pago.");

        Celular celular = celularRepository.findLockedById(solicitud.getCelular().getIdCelular())
                .orElseThrow(() -> new EntityNotFoundException("El celular de esta reserva ya no existe."));
        if (celular.getStock() == null || celular.getStock() < solicitud.getCantidad())
            throw new IllegalStateException("No hay stock suficiente para confirmar esta reserva. Revisa el inventario antes de aceptar el pago.");

        int stockAnterior = celular.getStock();
        celular.setStock(stockAnterior - solicitud.getCantidad());
        celularRepository.save(celular);

        solicitud.setMontoPagado(request.montoPagado().setScale(2, RoundingMode.HALF_UP));
        solicitud.setPagoVerificadoPor(usuario);
        solicitud.setFechaPagoVerificada(LocalDateTime.now());
        solicitud.setEstado(SolicitudReserva.Estado.PAGADA);
        SolicitudReserva guardada = solicitudRepository.save(solicitud);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setTipoMovimiento(MovimientoInventario.TipoMovimiento.SALIDA);
        movimiento.setOrigen(MovimientoInventario.OrigenMovimiento.RESERVA);
        movimiento.setIdCelular(celular.getIdCelular());
        movimiento.setCantidad(solicitud.getCantidad());
        movimiento.setPrecioUnitario(celular.getPrecioVenta());
        movimiento.setCostoTotal(celular.getPrecioVenta().multiply(BigDecimal.valueOf(solicitud.getCantidad())));
        movimiento.setDocumentoReferenciaTipo("RESERVA");
        movimiento.setDocumentoReferenciaId(solicitud.getIdSolicitud());
        movimiento.setObservaciones("Salida por reserva pagada " + solicitud.getCodigoSolicitud());
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockPosterior(celular.getStock());
        movimientoInventarioRepository.save(movimiento);

        String fechaPago = guardada.getFechaPagoVerificada().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String mensajeNegocio = "PAGO VERIFICADO · Reserva " + guardada.getCodigoSolicitud() + " · "
                + guardada.getNombreCliente() + " · " + guardada.getMetodoPago() + " · "
                + (guardada.getTarjetaUltimos4() == null ? "" : "tarjeta terminada en " + guardada.getTarjetaUltimos4() + " · ")
                + "S/ " + guardada.getMontoPagado().toPlainString() + " · " + fechaPago + ". Stock descontado.";
        String mensajeCliente = "Hola " + guardada.getNombreCliente() + ", la tienda verificó el pago de tu reserva "
                + guardada.getCodigoSolicitud() + " por S/ " + guardada.getMontoPagado().toPlainString()
                + ". Fecha de verificación: " + fechaPago + ". La reserva quedó confirmada.";
        registrarAvisoPago(guardada, "Pago verificado", mensajeCliente, mensajeNegocio);
        return convertir(guardada);
    }

    @Transactional(noRollbackFor = ReservaVencidaException.class)
    public SolicitudResponse reportarPago(String codigo, ReportarPagoReservaRequest request) {
        SolicitudReserva solicitud = solicitudRepository.findLockedByCodigoSolicitud(codigo)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la reserva indicada."));
        if (!solicitud.getTelefono().equals(normalizarTelefono(request.telefono())))
            throw new EntityNotFoundException("No se encontró la reserva indicada.");
        if (solicitud.getEstado() != SolicitudReserva.Estado.PENDIENTE_PAGO)
            throw new IllegalStateException("Esta reserva ya no acepta reportes de pago.");

        LocalDateTime ahora = LocalDateTime.now();
        if (solicitud.getFechaExpiracion() == null || !ahora.isBefore(solicitud.getFechaExpiracion())) {
            solicitud.setEstado(SolicitudReserva.Estado.VENCIDA);
            solicitudRepository.save(solicitud);
            throw new ReservaVencidaException("La reserva venció. Solicita una nueva reserva para continuar.");
        }
        boolean pagoConTarjeta = request.metodoPago() == SolicitudReserva.MetodoPago.TARJETA_CREDITO
                || request.metodoPago() == SolicitudReserva.MetodoPago.TARJETA_DEBITO;
        String ultimos4 = request.ultimos4Tarjeta() == null || request.ultimos4Tarjeta().isBlank()
                ? null : request.ultimos4Tarjeta().trim();
        if (pagoConTarjeta && (ultimos4 == null || !ultimos4.matches("[0-9]{4}")))
            throw new IllegalArgumentException("Para pago con tarjeta ingresa solo los últimos 4 dígitos.");
        if (!pagoConTarjeta) ultimos4 = null;

        solicitud.setMetodoPago(request.metodoPago());
        solicitud.setReferenciaPago(request.referenciaPago().trim());
        solicitud.setTarjetaUltimos4(ultimos4);
        solicitud.setFechaPagoReportado(ahora);
        solicitud.setEstado(SolicitudReserva.Estado.PAGO_REPORTADO);
        SolicitudReserva guardada = solicitudRepository.save(solicitud);

        String fecha = ahora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        String medio = guardada.getMetodoPago().name()
                + (ultimos4 == null ? "" : " · tarjeta terminada en " + ultimos4);
        String mensajeNegocio = "EL CLIENTE REPORTA UN PAGO · Reserva " + guardada.getCodigoSolicitud() + " · "
                + guardada.getNombreCliente() + " · " + medio + " · referencia " + guardada.getReferenciaPago()
                + " · informado " + fecha + ". Verifica el abono antes de aprobar.";
        String mensajeCliente = "Hola " + guardada.getNombreCliente() + ", recibimos tu aviso de pago para la reserva "
                + guardada.getCodigoSolicitud() + ". La tienda debe verificar el abono; te avisaremos cuando quede confirmado.";
        notificacionService.registrarParaRoles(Set.of(Usuario.Rol.ADMIN, Usuario.Rol.VENDEDOR),
                "SOLICITUD_RESERVA", "Cliente reportó un pago", mensajeNegocio, "/ventas/reservas/index.html");
        eventPublisher.publishEvent(new SolicitudReservaPagoEvent(guardada.getTelefono(), guardada.getEmail(),
                guardada.isAceptaContacto(), guardada.getNombreCliente(), guardada.getCodigoSolicitud(),
                "Pago reportado", mensajeCliente, mensajeNegocio));
        return convertir(guardada);
    }

    @Scheduled(fixedDelayString = "${app.reservas.expiration-check-ms:60000}")
    @Transactional
    public void expirarSolicitudesPendientes() {
        LocalDateTime ahora = LocalDateTime.now();
        List<SolicitudReserva> vencidas = solicitudRepository.findVencidasParaActualizar(ESTADOS_PENDIENTES, ahora);
        vencidas.forEach(solicitud -> solicitud.setEstado(SolicitudReserva.Estado.VENCIDA));
        solicitudRepository.saveAll(vencidas);
    }

    private void registrarAvisoPago(SolicitudReserva solicitud, String titulo, String mensajeCliente, String mensajeNegocio) {
        notificacionService.registrarParaRoles(Set.of(Usuario.Rol.ADMIN, Usuario.Rol.VENDEDOR),
                "SOLICITUD_RESERVA", titulo, mensajeNegocio, "/ventas/reservas/index.html");
        eventPublisher.publishEvent(new SolicitudReservaPagoEvent(solicitud.getTelefono(), solicitud.getEmail(),
                solicitud.isAceptaContacto(), solicitud.getNombreCliente(), solicitud.getCodigoSolicitud(),
                titulo, mensajeCliente, mensajeNegocio));
    }

    private SolicitudResponse convertir(SolicitudReserva solicitud) {
        Celular celular = solicitud.getCelular();
        String marca = celular.getMarca() == null ? null : celular.getMarca().getNombre();
        return new SolicitudResponse(
                solicitud.getIdSolicitud(), solicitud.getCodigoSolicitud(), solicitud.getNombreCliente(),
                solicitud.getTelefono(), solicitud.getEmail(), celular.getIdCelular(), celular.getModelo(),
                marca, solicitud.getCantidad(), solicitud.getComentario(), solicitud.getEstado(),
                solicitud.getFechaSolicitud(), solicitud.isAceptaContacto(), solicitud.getMontoEstimado(),
                solicitud.getMontoEsperado(), solicitud.getMontoPagado(), solicitud.getMetodoPago(),
                solicitud.getReferenciaPago(), solicitud.getPagoVerificadoPor(), solicitud.getFechaPagoVerificada(),
                solicitud.getFechaExpiracion(), solicitud.getFechaPagoReportado(), solicitud.getTarjetaUltimos4());
    }

    private String normalizarTelefono(String telefono) {
        return telefono == null ? "" : telefono.trim().replaceAll("\\D", "");
    }

    private String generarCodigoSolicitud() {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
        return "RSV" + fecha + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    public record ProductoPublico(Integer idCelular, String modelo, String marca, String descripcion,
                                  BigDecimal precio, String imagen, boolean destacado, boolean disponible) {}

    public record SolicitudRecibida(String mensaje, String codigoSolicitud, BigDecimal montoEsperado,
                                    LocalDateTime fechaExpiracion) {}

    public record SolicitudResponse(Integer idSolicitud, String codigoSolicitud, String nombreCliente,
                                    String telefono, String email, Integer idCelular, String modelo,
                                    String marca, Integer cantidad, String comentario,
                                    SolicitudReserva.Estado estado, LocalDateTime fechaSolicitud,
                                    boolean aceptaContacto, BigDecimal montoEstimado, BigDecimal montoEsperado,
                                    BigDecimal montoPagado, SolicitudReserva.MetodoPago metodoPago,
                                    String referenciaPago, String pagoVerificadoPor, LocalDateTime fechaPagoVerificada,
                                    LocalDateTime fechaExpiracion, LocalDateTime fechaPagoReportado,
                                    String tarjetaUltimos4) {}

    public static class ReservaVencidaException extends IllegalStateException {
        public ReservaVencidaException(String mensaje) { super(mensaje); }
    }

    public static class ProductoNoDisponibleException extends RuntimeException {
        public ProductoNoDisponibleException(String mensaje) { super(mensaje); }
    }

    public static class LimiteSolicitudesException extends RuntimeException {
        public LimiteSolicitudesException(String mensaje) { super(mensaje); }
    }
}
