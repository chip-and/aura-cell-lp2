package com.softwareventas.api.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificacionService {
    private static final Logger log = LoggerFactory.getLogger(EmailNotificacionService.class);

    private final ObjectProvider<JavaMailSender> senderProvider;
    private final boolean habilitado;
    private final String remitente;
    private final String host;

    public EmailNotificacionService(ObjectProvider<JavaMailSender> senderProvider,
                                    @Value("${app.email.enabled:false}") boolean habilitado,
                                    @Value("${app.email.from:}") String remitente,
                                    @Value("${spring.mail.host:}") String host) {
        this.senderProvider = senderProvider;
        this.habilitado = habilitado;
        this.remitente = remitente;
        this.host = host;
    }

    public void enviarReserva(String destinatario, String codigo, String contenido) {
        enviar(destinatario, "Solicitud de reserva recibida · " + codigo, codigo, contenido);
    }

    public void enviarActualizacionReserva(String destinatario, String codigo, String titulo, String contenido) {
        enviar(destinatario, titulo + " · " + codigo, codigo, contenido);
    }

    private void enviar(String destinatario, String asunto, String codigo, String contenido) {
        JavaMailSender sender = senderProvider.getIfAvailable();
        if (!habilitado || sender == null || host.isBlank() || remitente.isBlank()) {
            log.info("Simulación correo reserva {}: destinatario={} (configura SMTP para enviarlo).", codigo, destinatario);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(remitente);
            message.setTo(destinatario);
            message.setSubject(asunto);
            message.setText(contenido);
            sender.send(message);
            log.info("Correo de reserva {} enviado al cliente.", codigo);
        } catch (Exception error) {
            log.warn("No se pudo enviar el correo de reserva {}: {}", codigo, error.getClass().getSimpleName());
        }
    }
}
