package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Notificacion;
import com.softwareventas.api.modelo.PreferenciasUsuario;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.evento.NotificacionCreadaEvent;
import com.softwareventas.api.repositorio.NotificacionRepository;
import com.softwareventas.api.repositorio.PreferenciasUsuarioRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final PreferenciasUsuarioRepository preferenciasRepository;
    private final UsuarioRepository usuarioRepository;
    private final ApplicationEventPublisher eventPublisher;

    public NotificacionService(NotificacionRepository notificacionRepository,
                               PreferenciasUsuarioRepository preferenciasRepository,
                               UsuarioRepository usuarioRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.notificacionRepository = notificacionRepository;
        this.preferenciasRepository = preferenciasRepository;
        this.usuarioRepository = usuarioRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public BandejaResponse listar(String username) {
        Usuario usuario = usuarioActual(username);
        List<NotificacionResponse> items = notificacionRepository
                .findTop30ByIdUsuarioOrderByFechaCreacionDescIdNotificacionDesc(usuario.getIdUsuario())
                .stream().map(this::convertir).toList();
        return new BandejaResponse(items, notificacionRepository.countByIdUsuarioAndLeidaFalse(usuario.getIdUsuario()));
    }

    @Transactional
    public void marcarLeida(String username, Integer idNotificacion) {
        Usuario usuario = usuarioActual(username);
        Notificacion notificacion = notificacionRepository
                .findByIdNotificacionAndIdUsuario(idNotificacion, usuario.getIdUsuario())
                .orElseThrow(() -> new EntityNotFoundException("Notificación no encontrada."));
        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }

    @Transactional
    public void marcarTodasLeidas(String username) {
        Usuario usuario = usuarioActual(username);
        notificacionRepository.marcarTodasLeidas(usuario.getIdUsuario());
    }

    @Transactional
    public void registrar(String username, String tipo, String titulo, String mensaje, String url) {
        if (username == null || username.isBlank()) return;
        Set<Integer> destinatarios = new LinkedHashSet<>();
        usuarioRepository.findByUsername(username).ifPresent(usuario -> destinatarios.add(usuario.getIdUsuario()));
        if ("VENTA".equals(tipo) || "STOCK_BAJO".equals(tipo)) {
            usuarioRepository.findByRolAndActivoTrue(Usuario.Rol.ADMIN)
                    .forEach(admin -> destinatarios.add(admin.getIdUsuario()));
        }

        for (Integer idUsuario : destinatarios) {
            PreferenciasUsuario preferencias = preferenciasRepository.findById(idUsuario).orElse(null);
            boolean avisoOperativo = "SOLICITUD_RESERVA".equals(tipo) || "REPARACION_ASIGNADA".equals(tipo)
                    || "REPARACION_RESULTADO".equals(tipo);
            if (preferencias != null && !Boolean.TRUE.equals(preferencias.getNotificacionesHabilitadas()) && !avisoOperativo) continue;
            if ("VENTA".equals(tipo) && preferencias != null && !Boolean.TRUE.equals(preferencias.getNotificarVentas())) continue;
            if ("STOCK_BAJO".equals(tipo) && preferencias != null && !Boolean.TRUE.equals(preferencias.getNotificarStockBajo())) continue;

            Notificacion notificacion = new Notificacion();
            notificacion.setIdUsuario(idUsuario);
            notificacion.setTipo(tipo);
            notificacion.setTitulo(titulo);
            notificacion.setMensaje(mensaje);
            notificacion.setUrl(url);
            notificacionRepository.save(notificacion);
            eventPublisher.publishEvent(new NotificacionCreadaEvent(idUsuario, titulo, mensaje));
        }
    }

    @Transactional
    public void registrarParaRoles(Set<Usuario.Rol> roles, String tipo, String titulo, String mensaje, String url) {
        Set<Integer> destinatarios = new LinkedHashSet<>();
        for (Usuario.Rol rol : roles) {
            usuarioRepository.findByRolAndActivoTrue(rol)
                    .forEach(usuario -> destinatarios.add(usuario.getIdUsuario()));
        }

        for (Integer idUsuario : destinatarios) {
            PreferenciasUsuario preferencias = preferenciasRepository.findById(idUsuario).orElse(null);
            boolean avisoOperativo = "SOLICITUD_RESERVA".equals(tipo) || "REPARACION_ASIGNADA".equals(tipo)
                    || "REPARACION_RESULTADO".equals(tipo);
            if (preferencias != null && !Boolean.TRUE.equals(preferencias.getNotificacionesHabilitadas()) && !avisoOperativo) continue;

            Notificacion notificacion = new Notificacion();
            notificacion.setIdUsuario(idUsuario);
            notificacion.setTipo(tipo);
            notificacion.setTitulo(titulo);
            notificacion.setMensaje(mensaje);
            notificacion.setUrl(url);
            notificacionRepository.save(notificacion);
            eventPublisher.publishEvent(new NotificacionCreadaEvent(idUsuario, titulo, mensaje));
        }
    }

    private Usuario usuarioActual(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario."));
    }

    private NotificacionResponse convertir(Notificacion n) {
        return new NotificacionResponse(n.getIdNotificacion(), n.getTitulo(), n.getMensaje(), n.getTipo(),
                n.getUrl(), Boolean.TRUE.equals(n.getLeida()), n.getFechaCreacion());
    }

    public record NotificacionResponse(Integer idNotificacion, String titulo, String mensaje, String tipo,
                                       String url, boolean leida, LocalDateTime fechaCreacion) {}
    public record BandejaResponse(List<NotificacionResponse> items, long noLeidas) {}
}
