package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.ReparacionDtos;
import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.modelo.Reparacion;
import com.softwareventas.api.modelo.ReparacionHistorial;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.modelo.Venta;
import com.softwareventas.api.repositorio.ClienteRepository;
import com.softwareventas.api.repositorio.ReparacionHistorialRepository;
import com.softwareventas.api.repositorio.ReparacionRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import com.softwareventas.api.repositorio.VentaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class ReparacionService {
    private final ReparacionRepository reparacionRepository;
    private final ReparacionHistorialRepository historialRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final VentaRepository ventaRepository;
    private final NotificacionService notificacionService;

    public ReparacionService(ReparacionRepository reparacionRepository,
                             ReparacionHistorialRepository historialRepository,
                             ClienteRepository clienteRepository,
                             UsuarioRepository usuarioRepository,
                             VentaRepository ventaRepository,
                             NotificacionService notificacionService) {
        this.reparacionRepository = reparacionRepository;
        this.historialRepository = historialRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.ventaRepository = ventaRepository;
        this.notificacionService = notificacionService;
    }

    @Transactional(readOnly = true)
    public ReparacionDtos.Catalogos catalogos(Usuario actor) {
        List<ReparacionDtos.TecnicoOpcion> tecnicos = actor.getRol() == Usuario.Rol.ADMIN || actor.getRol() == Usuario.Rol.VENDEDOR
                ? usuarioRepository.findByRolAndActivoTrue(Usuario.Rol.TECNICO).stream()
                    .map(tecnico -> new ReparacionDtos.TecnicoOpcion(tecnico.getIdUsuario(), nombreUsuario(tecnico)))
                    .toList()
                : List.of();
        return new ReparacionDtos.Catalogos(List.of(), tecnicos);
    }

    @Transactional(readOnly = true)
    public List<ReparacionDtos.ClienteOpcion> buscarClientes(String termino) {
        String filtro = termino == null ? "" : termino.trim();
        return clienteRepository.buscarOpcionesParaReparacion(filtro, PageRequest.of(0, 20)).stream()
                .map(cliente -> new ReparacionDtos.ClienteOpcion(
                        cliente.getIdCliente(), cliente.getNombre(), cliente.getTelefono()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReparacionDtos.Fila> listar(Usuario actor) {
        List<Reparacion> ordenes = switch (actor.getRol()) {
            case ADMIN -> reparacionRepository.findAllByOrderByFechaIngresoDesc();
            case VENDEDOR -> reparacionRepository.findByCreadoPor_IdUsuarioOrderByFechaIngresoDesc(actor.getIdUsuario());
            default -> reparacionRepository.findByTecnico_IdUsuarioOrderByFechaIngresoDesc(actor.getIdUsuario());
        };
        return ordenes.stream().map(this::fila).toList();
    }

    @Transactional(readOnly = true)
    public ReparacionDtos.Detalle obtener(Long id, Usuario actor) {
        return detalle(ordenAccesible(id, actor));
    }

    @Transactional
    public ReparacionDtos.Detalle crear(ReparacionDtos.CrearRequest request, Usuario actor) {
        if (actor.getRol() != Usuario.Rol.ADMIN && actor.getRol() != Usuario.Rol.VENDEDOR) {
            throw new AccessDeniedException("La recepción del equipo debe registrarla un vendedor.");
        }
        Cliente cliente = clienteRepository.findById(request.getIdCliente())
                .filter(item -> Boolean.TRUE.equals(item.getActivo()))
                .orElseThrow(() -> new EntityNotFoundException("No se encontró un cliente activo con ese ID."));

        if (request.getIdTecnico() == null) {
            throw new IllegalArgumentException("Asigna un técnico responsable antes de enviar la orden al taller.");
        }
        Usuario tecnico = buscarTecnicoActivo(request.getIdTecnico());

        Reparacion orden = new Reparacion();
        Reparacion.TipoAtencion tipoAtencion = request.getTipoAtencion() == null
                ? Reparacion.TipoAtencion.REPARACION : request.getTipoAtencion();
        Integer idVentaGarantia = request.getIdVentaGarantia();
        String referenciaGarantia = null;
        if (tipoAtencion == Reparacion.TipoAtencion.GARANTIA) {
            if (idVentaGarantia == null) {
                throw new IllegalArgumentException("Selecciona una venta del cliente cuya garantía siga vigente.");
            }
            Venta venta = ventaRepository.findById(idVentaGarantia)
                    .orElseThrow(() -> new EntityNotFoundException("No se encontró la venta indicada para la garantía."));
            if (!Boolean.TRUE.equals(venta.getEstado()) || !request.getIdCliente().equals(venta.getIdcliente())) {
                throw new IllegalArgumentException("La venta debe estar activa y pertenecer al cliente seleccionado.");
            }
            if (venta.getFecha() == null) {
                throw new IllegalArgumentException("La venta no tiene fecha para verificar la garantía.");
            }
            java.time.LocalDate fechaVenta = venta.getFecha().toLocalDateTime().toLocalDate();
            java.time.LocalDate vence = venta.getFechaGarantiaHasta() == null
                    ? fechaVenta.plusDays(5) : venta.getFechaGarantiaHasta();
            java.time.LocalDate hoy = java.time.LocalDate.now(java.time.ZoneId.of("America/Lima"));
            if (fechaVenta.isAfter(hoy) || hoy.isAfter(vence)) {
                throw new IllegalArgumentException("La garantía de la venta venció. Solo cubre hasta 5 días calendario desde la compra.");
            }
            referenciaGarantia = "Venta #" + venta.getIdventa() + " · comprobante #" + venta.getIdcomprobante()
                    + " · válida hasta " + vence;
        } else if (idVentaGarantia != null || limpiar(request.getReferenciaGarantia()) != null) {
            throw new IllegalArgumentException("La venta de garantía solo corresponde a una atención por garantía.");
        }
        if (tipoAtencion == Reparacion.TipoAtencion.GARANTIA && request.getCostoEstimado() != null) {
            throw new IllegalArgumentException("La atención por garantía inicia sin costo hasta evaluar la cobertura.");
        }
        orden.setCliente(cliente);
        orden.setTecnico(tecnico);
        orden.setCreadoPor(actor);
        orden.setIdVentaGarantia(idVentaGarantia);
        orden.setTipoEquipo(limpiar(request.getTipoEquipo()));
        orden.setMarca(limpiar(request.getMarca()));
        orden.setModelo(limpiar(request.getModelo()));
        orden.setAccesoriosEntregados(limpiar(request.getAccesoriosEntregados()));
        orden.setFallaReportada(limpiar(request.getFallaReportada()));
        orden.setTipoAtencion(tipoAtencion);
        orden.setReferenciaGarantia(referenciaGarantia);
        orden.setDecisionGarantia(tipoAtencion == Reparacion.TipoAtencion.GARANTIA
                ? Reparacion.DecisionGarantia.PENDIENTE : Reparacion.DecisionGarantia.NO_APLICA);
        orden.setPrioridad(request.getPrioridad() == null ? Reparacion.Prioridad.NORMAL : request.getPrioridad());
        orden.setCostoEstimado(request.getCostoEstimado());
        orden.setFechaPrometida(request.getFechaPrometida());
        orden.setEstado(Reparacion.Estado.RECIBIDA);

        reparacionRepository.saveAndFlush(orden);
        orden.setCodigo(String.format(Locale.ROOT, "REP-%06d", orden.getIdReparacion()));
        registrar(orden, actor, null, Reparacion.Estado.RECIBIDA,
                combinar("Equipo recibido en el taller.", request.getNotaIngreso()));
        notificacionService.registrar(tecnico.getUsername(), "REPARACION_ASIGNADA",
                "Nueva reparación asignada: " + orden.getCodigo(), mensajeAsignacion(orden, request.getNotaIngreso()),
                "/ventas/reparaciones/index.html");
        return detalle(orden);
    }

    @Transactional
    public ReparacionDtos.Detalle actualizarAvance(Long id, ReparacionDtos.AvanceRequest request, Usuario actor) {
        Reparacion orden = ordenAccesible(id, actor);
        Reparacion.Estado anterior = orden.getEstado();
        Reparacion.Estado siguiente = request.getEstado();
        Reparacion.DecisionGarantia decisionNueva = request.getDecisionGarantia();
        String diagnosticoNuevo = limpiar(request.getDiagnostico());

        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.REPARACION && decisionNueva != null &&
                decisionNueva != Reparacion.DecisionGarantia.NO_APLICA) {
            throw new IllegalArgumentException("Una reparación regular no tiene evaluación de garantía.");
        }
        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.GARANTIA &&
                decisionNueva == Reparacion.DecisionGarantia.NO_APLICA) {
            throw new IllegalArgumentException("Selecciona si la garantía fue aprobada o rechazada.");
        }
        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.GARANTIA &&
                orden.getDecisionGarantia() == Reparacion.DecisionGarantia.PENDIENTE &&
                decisionNueva != null && decisionNueva != Reparacion.DecisionGarantia.PENDIENTE &&
                diagnosticoNuevo == null && limpiar(orden.getDiagnostico()) == null) {
            throw new IllegalArgumentException("Registra el diagnóstico antes de aprobar o rechazar la garantía.");
        }
        if (siguiente == Reparacion.Estado.NO_REPARABLE && diagnosticoNuevo == null && limpiar(orden.getDiagnostico()) == null) {
            throw new IllegalArgumentException("Registra el diagnóstico que explica por qué el equipo no puede repararse.");
        }
        if (decisionNueva != null) orden.setDecisionGarantia(decisionNueva);
        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.GARANTIA &&
                orden.getDecisionGarantia() == Reparacion.DecisionGarantia.PENDIENTE &&
                (siguiente == Reparacion.Estado.ESPERA_REPUESTO || siguiente == Reparacion.Estado.EN_REPARACION ||
                        siguiente == Reparacion.Estado.LISTA || siguiente == Reparacion.Estado.ENTREGADA)) {
            throw new IllegalArgumentException("Primero registra el diagnóstico y aprueba o rechaza la garantía antes de reparar o entregar el equipo.");
        }
        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.GARANTIA &&
                orden.getDecisionGarantia() == Reparacion.DecisionGarantia.APROBADA &&
                request.getCostoFinal() != null && request.getCostoFinal().signum() > 0) {
            throw new IllegalArgumentException("Una garantía aprobada no puede registrar un costo para el cliente.");
        }

        if (actor.getRol() == Usuario.Rol.TECNICO) {
            if (siguiente == Reparacion.Estado.ENTREGADA || siguiente == Reparacion.Estado.ANULADA) {
                throw new IllegalArgumentException("El técnico puede marcar la orden como lista; la entrega o anulación debe confirmarla un administrador.");
            }
            if (anterior != siguiente && !transicionPermitida(anterior, siguiente)) {
                throw new IllegalArgumentException("Ese cambio de estado no está permitido desde " + anterior + ".");
            }
        }

        orden.setDiagnostico(diagnosticoNuevo);
        orden.setTrabajoRealizado(limpiar(request.getTrabajoRealizado()));
        orden.setRepuestosUsados(limpiar(request.getRepuestosUsados()));
        if (request.getCostoFinal() != null) orden.setCostoFinal(request.getCostoFinal());
        if (orden.getTipoAtencion() == Reparacion.TipoAtencion.GARANTIA &&
                orden.getDecisionGarantia() == Reparacion.DecisionGarantia.APROBADA) {
            orden.setCostoEstimado(java.math.BigDecimal.ZERO);
            orden.setCostoFinal(java.math.BigDecimal.ZERO);
        }
        orden.setEstado(siguiente);

        LocalDateTime ahora = LocalDateTime.now();
        if (siguiente == Reparacion.Estado.LISTA && anterior != Reparacion.Estado.LISTA) orden.setFechaLista(ahora);
        if (siguiente == Reparacion.Estado.ENTREGADA && anterior != Reparacion.Estado.ENTREGADA) orden.setFechaEntrega(ahora);
        String detalle = request.getComentario();
        if (limpiar(detalle) == null && anterior != siguiente) detalle = "Estado actualizado a " + siguiente + ".";
        if (limpiar(detalle) == null) detalle = "Se actualizaron los datos del trabajo técnico.";
        registrar(orden, actor, anterior, siguiente, limpiar(detalle));
        if (actor.getRol() == Usuario.Rol.TECNICO && anterior != siguiente
                && (siguiente == Reparacion.Estado.LISTA || siguiente == Reparacion.Estado.NO_REPARABLE)) {
            String resultado = siguiente == Reparacion.Estado.LISTA ? "reparada y lista para entregar" : "no reparable";
            String mensaje = "Orden " + orden.getCodigo() + " · " + orden.getCliente().getNombreCompleto()
                    + " · " + orden.getTipoEquipo() + " " + limpiar(orden.getMarca()) + " " + limpiar(orden.getModelo())
                    + " · Resultado: " + resultado + " · Diagnóstico: " + limpiar(orden.getDiagnostico())
                    + " · Trabajo: " + limpiar(orden.getTrabajoRealizado());
            notificacionService.registrar(orden.getCreadoPor().getUsername(), "REPARACION_RESULTADO",
                    siguiente == Reparacion.Estado.LISTA ? "Equipo reparado" : "Equipo no reparable",
                    mensaje, "/ventas/reparaciones/index.html");
        }
        return detalle(orden);
    }

    @Transactional
    public ReparacionDtos.Detalle asignarTecnico(Long id, Integer idTecnico, Usuario actor) {
        if (actor.getRol() != Usuario.Rol.ADMIN && actor.getRol() != Usuario.Rol.VENDEDOR) {
            throw new AccessDeniedException("Solo ventas o administración pueden asignar el técnico.");
        }
        Reparacion orden = obtenerOrden(id);
        Usuario tecnico = buscarTecnicoActivo(idTecnico);
        Reparacion.Estado estado = orden.getEstado();
        Integer tecnicoAnterior = orden.getTecnico() == null ? null : orden.getTecnico().getIdUsuario();
        orden.setTecnico(tecnico);
        registrar(orden, actor, estado, estado, "Orden asignada a " + nombreUsuario(tecnico) + ".");
        if (!tecnico.getIdUsuario().equals(tecnicoAnterior)) {
            notificacionService.registrar(tecnico.getUsername(), "REPARACION_ASIGNADA",
                    "Reparación asignada: " + orden.getCodigo(), mensajeAsignacion(orden, null),
                    "/ventas/reparaciones/index.html");
        }
        return detalle(orden);
    }

    private Reparacion ordenAccesible(Long id, Usuario actor) {
        Reparacion orden = obtenerOrden(id);
        boolean vendedorPropietario = actor.getRol() == Usuario.Rol.VENDEDOR && orden.getCreadoPor() != null
                && orden.getCreadoPor().getIdUsuario().equals(actor.getIdUsuario());
        boolean tecnicoAsignado = actor.getRol() == Usuario.Rol.TECNICO && orden.getTecnico() != null
                && orden.getTecnico().getIdUsuario().equals(actor.getIdUsuario());
        if (actor.getRol() != Usuario.Rol.ADMIN && !vendedorPropietario && !tecnicoAsignado) {
            throw new AccessDeniedException("No tienes acceso a esta orden de reparación.");
        }
        return orden;
    }

    private Reparacion obtenerOrden(Long id) {
        return reparacionRepository.findByIdReparacion(id)
                .orElseThrow(() -> new EntityNotFoundException("Orden de reparación no encontrada."));
    }

    private Usuario buscarTecnicoActivo(Integer idTecnico) {
        Usuario tecnico = usuarioRepository.findById(idTecnico)
                .orElseThrow(() -> new EntityNotFoundException("Técnico no encontrado."));
        if (tecnico.getRol() != Usuario.Rol.TECNICO || !Boolean.TRUE.equals(tecnico.getActivo())) {
            throw new IllegalArgumentException("Selecciona una cuenta activa con rol Técnico.");
        }
        return tecnico;
    }

    private boolean transicionPermitida(Reparacion.Estado anterior, Reparacion.Estado siguiente) {
        return switch (anterior) {
            case RECIBIDA -> siguiente == Reparacion.Estado.EN_DIAGNOSTICO;
            case EN_DIAGNOSTICO -> siguiente == Reparacion.Estado.ESPERA_REPUESTO ||
                    siguiente == Reparacion.Estado.EN_REPARACION || siguiente == Reparacion.Estado.LISTA ||
                    siguiente == Reparacion.Estado.NO_REPARABLE;
            case ESPERA_REPUESTO -> siguiente == Reparacion.Estado.EN_REPARACION || siguiente == Reparacion.Estado.NO_REPARABLE;
            case EN_REPARACION -> siguiente == Reparacion.Estado.ESPERA_REPUESTO || siguiente == Reparacion.Estado.LISTA ||
                    siguiente == Reparacion.Estado.NO_REPARABLE;
            case LISTA, NO_REPARABLE, ENTREGADA, ANULADA -> false;
        };
    }

    private String mensajeAsignacion(Reparacion orden, String notaIngreso) {
        return "Orden: " + orden.getCodigo() + "\nCliente: " + orden.getCliente().getNombreCompleto()
                + " · Teléfono: " + orden.getCliente().getTelefono() + "\nEquipo: " + orden.getTipoEquipo()
                + " · Marca: " + orden.getMarca() + " · Modelo: " + orden.getModelo()
                + "\nAtención: " + orden.getTipoAtencion() + (orden.getReferenciaGarantia() == null ? "" : " · " + orden.getReferenciaGarantia())
                + "\nPrioridad: " + orden.getPrioridad() + " · Fecha prometida: " + orden.getFechaPrometida()
                + "\nFalla reportada: " + orden.getFallaReportada()
                + "\nAccesorios: " + orden.getAccesoriosEntregados()
                + "\nNota de recepción: " + notaIngreso;
    }

    private void registrar(Reparacion orden, Usuario actor, Reparacion.Estado anterior,
                           Reparacion.Estado nuevo, String detalle) {
        ReparacionHistorial historial = new ReparacionHistorial();
        historial.setReparacion(orden);
        historial.setUsuario(actor);
        historial.setEstadoAnterior(anterior);
        historial.setEstadoNuevo(nuevo);
        historial.setDetalle(detalle);
        historialRepository.save(historial);
    }

    private ReparacionDtos.Fila fila(Reparacion orden) {
        return new ReparacionDtos.Fila(
                orden.getIdReparacion(), orden.getCodigo(), orden.getCliente().getNombreCompleto(),
                orden.getCliente().getTelefono(),
                orden.getTecnico() == null ? null : orden.getTecnico().getIdUsuario(),
                orden.getTecnico() == null ? "Sin asignar" : nombreUsuario(orden.getTecnico()),
                orden.getTipoEquipo(), orden.getMarca(), orden.getModelo(), orden.getFallaReportada(),
                orden.getTipoAtencion(), orden.getReferenciaGarantia(), orden.getDecisionGarantia(),
                orden.getEstado(), orden.getPrioridad(), orden.getCostoEstimado(), orden.getCostoFinal(),
                orden.getFechaPrometida(), orden.getFechaIngreso(), orden.getFechaActualizacion());
    }

    private ReparacionDtos.Detalle detalle(Reparacion orden) {
        List<ReparacionDtos.Historial> eventos = historialRepository
                .findByReparacion_IdReparacionOrderByFechaDesc(orden.getIdReparacion()).stream()
                .map(evento -> new ReparacionDtos.Historial(
                        evento.getFecha(), evento.getUsuario() == null ? "Sistema" : nombreUsuario(evento.getUsuario()),
                        evento.getEstadoAnterior(), evento.getEstadoNuevo(), evento.getDetalle()))
                .toList();
        return new ReparacionDtos.Detalle(fila(orden), orden.getAccesoriosEntregados(), orden.getDiagnostico(),
                orden.getTrabajoRealizado(), orden.getRepuestosUsados(), orden.getFechaLista(), orden.getFechaEntrega(), eventos);
    }

    private String nombreUsuario(Usuario usuario) {
        String nombre = limpiar(usuario.getNombreCompleto());
        return nombre == null ? usuario.getUsername() : nombre;
    }

    private String combinar(String principal, String adicional) {
        String limpio = limpiar(adicional);
        return limpio == null ? principal : principal + " " + limpio;
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
