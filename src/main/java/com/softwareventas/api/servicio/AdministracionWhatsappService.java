package com.softwareventas.api.servicio;

import com.softwareventas.api.configuracion.WhatsappProperties;
import com.softwareventas.api.modelo.Trabajador;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.TrabajadorRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class AdministracionWhatsappService {
    private final TrabajadorRepository trabajadorRepository;
    private final UsuarioRepository usuarioRepository;
    private final WhatsappProperties properties;

    public AdministracionWhatsappService(TrabajadorRepository trabajadorRepository, UsuarioRepository usuarioRepository,
                                         WhatsappProperties properties) {
        this.trabajadorRepository = trabajadorRepository;
        this.usuarioRepository = usuarioRepository;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public PanelResponse obtenerPanel() {
        List<TrabajadorWhatsapp> trabajadores = trabajadorRepository.findAll().stream()
            .sorted(Comparator.comparing(t -> (t.getPersona().getApellido() + " " + t.getPersona().getNombre()).toLowerCase()))
            .map(this::convertir).toList();
        return new PanelResponse(properties.isEnabled(), properties.isConfigured(),
            properties.isEnabled() && properties.isConfigured(), trabajadores);
    }

    @Transactional(readOnly = true)
    public MiCuentaWhatsapp obtenerMiCuenta(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario."));
        return new MiCuentaWhatsapp(usuario.getWhatsappTelefono(),
            Boolean.TRUE.equals(usuario.getWhatsappNotificacionesHabilitadas()),
            usuario.getWhatsappConsentimientoFecha(), usuario.getWhatsappDesactivadoFecha(),
            properties.isEnabled() && properties.isConfigured());
    }

    @Transactional
    public MiCuentaWhatsapp actualizarMiCuenta(String username, MiCuentaWhatsappRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario."));
        if (request == null || request.habilitada() == null) {
            throw new IllegalArgumentException("Indica si deseas activar o desactivar tus avisos de WhatsApp.");
        }
        if (request.habilitada()) {
            if (!Boolean.TRUE.equals(request.consentimientoConfirmado())) {
                throw new IllegalArgumentException("Confirma que autorizas recibir avisos en ese número.");
            }
            String telefonoIngresado = request.telefono() == null ? "" : request.telefono().trim();
            if (!telefonoIngresado.matches("[0-9]{7,15}")) {
                throw new IllegalArgumentException("Ingresa solo números, entre 7 y 15 dígitos.");
            }
            String telefono = WhatsappPhoneNumber.normalizar(telefonoIngresado, properties.getDefaultCountryCode()).orElse(null);
            if (telefono == null) throw new IllegalArgumentException("Ingresa un número móvil válido con su código de país o de 9 dígitos.");
            usuario.setWhatsappTelefono(telefono);
            usuario.setWhatsappNotificacionesHabilitadas(true);
            usuario.setWhatsappConsentimientoFecha(LocalDateTime.now());
            usuario.setWhatsappDesactivadoFecha(null);
        } else {
            usuario.setWhatsappNotificacionesHabilitadas(false);
            usuario.setWhatsappDesactivadoFecha(LocalDateTime.now());
        }
        usuarioRepository.save(usuario);
        return obtenerMiCuenta(username);
    }

    @Transactional
    public TrabajadorWhatsapp actualizar(Integer idTrabajador, CambioWhatsappRequest request, String username) {
        Trabajador trabajador = trabajadorRepository.findById(idTrabajador)
            .orElseThrow(() -> new EntityNotFoundException("Trabajador no encontrado."));
        if (request == null || request.habilitada() == null) {
            throw new IllegalArgumentException("Indica si las notificaciones de WhatsApp deben activarse o desactivarse.");
        }

        if (request.habilitada()) {
            if (!Boolean.TRUE.equals(trabajador.getActivo())) {
                throw new IllegalArgumentException("Activa primero la ficha del trabajador para habilitar WhatsApp.");
            }
            if (!Boolean.TRUE.equals(request.consentimientoConfirmado())) {
                throw new IllegalArgumentException("Confirma que el trabajador autorizó recibir avisos por WhatsApp.");
            }
            String telefonoAutorizado = WhatsappPhoneNumber.normalizar(
                trabajador.getPersona().getTelefono(), properties.getDefaultCountryCode()).orElse(null);
            if (telefonoAutorizado == null) {
                throw new IllegalArgumentException("Registra un número móvil válido en la ficha de la Persona antes de activar WhatsApp.");
            }
            Usuario administrador = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario administrador."));
            trabajador.setWhatsappNotificacionesHabilitadas(true);
            trabajador.setWhatsappTelefonoAutorizado(telefonoAutorizado);
            trabajador.setWhatsappConsentimientoFecha(LocalDateTime.now());
            trabajador.setWhatsappConsentimientoPor(administrador.getIdUsuario());
            trabajador.setWhatsappDesactivadoFecha(null);
        } else {
            trabajador.setWhatsappNotificacionesHabilitadas(false);
            trabajador.setWhatsappDesactivadoFecha(LocalDateTime.now());
        }
        return convertir(trabajadorRepository.save(trabajador));
    }

    private TrabajadorWhatsapp convertir(Trabajador trabajador) {
        String telefono = trabajador.getPersona().getTelefono();
        String actualNormalizado = WhatsappPhoneNumber.normalizar(telefono, properties.getDefaultCountryCode()).orElse(null);
        boolean telefonoCoincide = actualNormalizado != null && actualNormalizado.equals(trabajador.getWhatsappTelefonoAutorizado());
        boolean cuentaActiva = usuarioRepository.existsByPersona_IdPersonaAndActivoTrue(trabajador.getPersona().getIdPersona());
        return new TrabajadorWhatsapp(trabajador.getIdTrabajador(), trabajador.getPersona().getNombre(),
            trabajador.getPersona().getApellido(), telefono, trabajador.getCargo(), Boolean.TRUE.equals(trabajador.getActivo()),
            cuentaActiva, WhatsappPhoneNumber.normalizar(telefono, properties.getDefaultCountryCode()).isPresent(),
            Boolean.TRUE.equals(trabajador.getWhatsappNotificacionesHabilitadas()), telefonoCoincide,
            trabajador.getWhatsappConsentimientoFecha(), trabajador.getWhatsappDesactivadoFecha());
    }

    public record CambioWhatsappRequest(Boolean habilitada, Boolean consentimientoConfirmado) {}
    public record MiCuentaWhatsappRequest(String telefono, Boolean habilitada, Boolean consentimientoConfirmado) {}
    public record MiCuentaWhatsapp(String telefono, boolean habilitada, LocalDateTime consentimientoFecha,
                                   LocalDateTime desactivadoFecha, boolean envioActivo) {}
    public record PanelResponse(boolean envioHabilitado, boolean configuracionCompleta, boolean envioActivo,
                                List<TrabajadorWhatsapp> trabajadores) {}
    public record TrabajadorWhatsapp(Integer idTrabajador, String nombre, String apellido, String telefono, String cargo,
                                     boolean activo, boolean cuentaActiva, boolean telefonoValido, boolean whatsappHabilitado,
                                     boolean telefonoCoincide, LocalDateTime consentimientoFecha,
                                     LocalDateTime desactivadoFecha) {}
}
