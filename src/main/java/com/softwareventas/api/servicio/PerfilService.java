package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.PreferenciasUsuario;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.PreferenciasUsuarioRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Service
public class PerfilService {

    private static final Set<String> TEMAS_PERMITIDOS = Set.of("light", "dark", "system");

    private final UsuarioRepository usuarioRepository;
    private final PreferenciasUsuarioRepository preferenciasRepository;
    private final PasswordEncoder passwordEncoder;

    public PerfilService(UsuarioRepository usuarioRepository,
                         PreferenciasUsuarioRepository preferenciasRepository,
                         PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.preferenciasRepository = preferenciasRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PerfilResponse obtenerPerfil(String username) {
        return convertir(usuarioActual(username));
    }

    @Transactional
    public PerfilResponse actualizarPerfil(String username, ActualizarPerfilRequest request) {
        Usuario usuario = usuarioActual(username);
        String nombre = request.nombreCompleto().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByEmail(email).ifPresent(otro -> {
            if (!otro.getIdUsuario().equals(usuario.getIdUsuario())) {
                throw new IllegalArgumentException("Ese correo ya está asociado a otra cuenta.");
            }
        });
        usuario.setNombreCompleto(nombre);
        usuario.setEmail(email);
        return convertir(usuarioRepository.save(usuario));
    }

    @Transactional
    public PerfilResponse actualizarFoto(String username, String url) {
        Usuario usuario = usuarioActual(username);
        usuario.setFotoPerfil(url);
        return convertir(usuarioRepository.save(usuario));
    }

    @Transactional
    public PreferenciasResponse obtenerPreferencias(String username) {
        Usuario usuario = usuarioActual(username);
        return convertir(obtenerOCrearPreferencias(usuario));
    }

    @Transactional
    public PreferenciasResponse actualizarPreferencias(String username, PreferenciasRequest request) {
        Usuario usuario = usuarioActual(username);
        PreferenciasUsuario preferencias = obtenerOCrearPreferencias(usuario);
        String tema = request.tema() == null ? "system" : request.tema().trim().toLowerCase(Locale.ROOT);
        if (!TEMAS_PERMITIDOS.contains(tema)) throw new IllegalArgumentException("El tema seleccionado no es válido.");
        preferencias.setNotificacionesHabilitadas(request.notificacionesHabilitadas());
        preferencias.setNotificarVentas(request.notificarVentas());
        preferencias.setNotificarStockBajo(request.notificarStockBajo());
        preferencias.setSonidoNotificaciones(request.sonidoNotificaciones());
        preferencias.setTema(tema);
        return convertir(preferenciasRepository.save(preferencias));
    }

    @Transactional
    public void cambiarContrasena(String username, CambiarContrasenaRequest request) {
        Usuario usuario = usuarioActual(username);
        if (!passwordEncoder.matches(request.contrasenaActual(), usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual no coincide.");
        }
        if (request.contrasenaNueva().length() < 8) {
            throw new IllegalArgumentException("La nueva contraseña debe tener al menos 8 caracteres.");
        }
        if (passwordEncoder.matches(request.contrasenaNueva(), usuario.getPassword())) {
            throw new IllegalArgumentException("La nueva contraseña debe ser distinta de la actual.");
        }
        usuario.setPassword(passwordEncoder.encode(request.contrasenaNueva()));
        usuarioRepository.save(usuario);
    }

    private Usuario usuarioActual(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el perfil de usuario."));
    }

    private PreferenciasUsuario obtenerOCrearPreferencias(Usuario usuario) {
        return preferenciasRepository.findById(usuario.getIdUsuario()).orElseGet(() -> {
            PreferenciasUsuario preferencias = new PreferenciasUsuario();
            preferencias.setIdUsuario(usuario.getIdUsuario());
            return preferenciasRepository.save(preferencias);
        });
    }

    private PerfilResponse convertir(Usuario usuario) {
        return new PerfilResponse(usuario.getIdUsuario(), usuario.getUsername(), usuario.getNombreCompleto(),
                usuario.getEmail(), usuario.getRol().name(), usuario.getFotoPerfil(), usuario.getFechaCreacion());
    }

    private PreferenciasResponse convertir(PreferenciasUsuario preferencias) {
        return new PreferenciasResponse(preferencias.getNotificacionesHabilitadas(), preferencias.getNotificarVentas(),
                preferencias.getNotificarStockBajo(), preferencias.getSonidoNotificaciones(), preferencias.getTema(),
                preferencias.getFechaActualizacion());
    }

    public record PerfilResponse(Integer idUsuario, String username, String nombreCompleto, String email,
                                 String rol, String fotoPerfil, LocalDateTime fechaCreacion) {}

    public record ActualizarPerfilRequest(
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(max = 120) String nombreCompleto,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Email @jakarta.validation.constraints.Size(max = 100) String email) {}

    public record PreferenciasRequest(Boolean notificacionesHabilitadas, Boolean notificarVentas,
                                      Boolean notificarStockBajo, Boolean sonidoNotificaciones, String tema) {
        public PreferenciasRequest {
            notificacionesHabilitadas = notificacionesHabilitadas == null || notificacionesHabilitadas;
            notificarVentas = notificarVentas == null || notificarVentas;
            notificarStockBajo = notificarStockBajo == null || notificarStockBajo;
            sonidoNotificaciones = Boolean.TRUE.equals(sonidoNotificaciones);
        }
    }

    public record PreferenciasResponse(Boolean notificacionesHabilitadas, Boolean notificarVentas,
                                       Boolean notificarStockBajo, Boolean sonidoNotificaciones,
                                       String tema, LocalDateTime fechaActualizacion) {}

    public record CambiarContrasenaRequest(
            @jakarta.validation.constraints.NotBlank String contrasenaActual,
            @jakarta.validation.constraints.NotBlank @jakarta.validation.constraints.Size(min = 8, max = 100) String contrasenaNueva) {}
}
