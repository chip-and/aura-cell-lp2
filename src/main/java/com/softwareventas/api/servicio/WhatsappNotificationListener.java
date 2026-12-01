package com.softwareventas.api.servicio;

import com.softwareventas.api.configuracion.WhatsappProperties;
import com.softwareventas.api.evento.NotificacionCreadaEvent;
import com.softwareventas.api.modelo.Trabajador;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.TrabajadorRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class WhatsappNotificationListener {
    private static final Logger log = LoggerFactory.getLogger(WhatsappNotificationListener.class);

    private final UsuarioRepository usuarioRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final WhatsappCloudApiClient whatsappClient;
    private final WhatsappProperties properties;

    public WhatsappNotificationListener(UsuarioRepository usuarioRepository, TrabajadorRepository trabajadorRepository,
                                        WhatsappCloudApiClient whatsappClient, WhatsappProperties properties) {
        this.usuarioRepository = usuarioRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.whatsappClient = whatsappClient;
        this.properties = properties;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void enviarSiCorresponde(NotificacionCreadaEvent event) {
        if (!whatsappClient.estaListo()) return;
        try {
            Usuario usuario = usuarioRepository.findById(event.idUsuario()).orElse(null);
            if (usuario == null || !Boolean.TRUE.equals(usuario.getActivo())) return;

            if (Boolean.TRUE.equals(usuario.getWhatsappNotificacionesHabilitadas())) {
                String telefonoUsuario = WhatsappPhoneNumber.normalizar(
                    usuario.getWhatsappTelefono(), properties.getDefaultCountryCode()).orElse(null);
                if (telefonoUsuario != null) whatsappClient.enviarPlantilla(telefonoUsuario, event.titulo(), event.mensaje());
                return;
            }
            if (usuario.getPersona() == null) return;

            Trabajador trabajador = trabajadorRepository
                .findByPersona_IdPersonaAndActivoTrue(usuario.getPersona().getIdPersona()).orElse(null);
            if (trabajador == null || !Boolean.TRUE.equals(trabajador.getWhatsappNotificacionesHabilitadas())) return;

            String telefonoActual = WhatsappPhoneNumber.normalizar(
                trabajador.getPersona().getTelefono(), properties.getDefaultCountryCode()).orElse(null);
            if (telefonoActual == null || !telefonoActual.equals(trabajador.getWhatsappTelefonoAutorizado())) return;

            whatsappClient.enviarPlantilla(telefonoActual, event.titulo(), event.mensaje());
        } catch (Exception error) {
            log.warn("No se pudo enviar una notificación de WhatsApp para el usuario {}: {}",
                event.idUsuario(), error.getClass().getSimpleName());
        }
    }
}
