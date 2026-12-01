package com.softwareventas.api.servicio;

import com.softwareventas.api.configuracion.WhatsappProperties;
import com.softwareventas.api.evento.SolicitudReservaCreadaEvent;
import com.softwareventas.api.evento.SolicitudReservaPagoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

@Component
public class SolicitudReservaWhatsappListener {
    private static final Logger log = LoggerFactory.getLogger(SolicitudReservaWhatsappListener.class);

    private final WhatsappCloudApiClient whatsappClient;
    private final WhatsappProperties properties;
    private final EmailNotificacionService emailService;

    public SolicitudReservaWhatsappListener(WhatsappCloudApiClient whatsappClient, WhatsappProperties properties,
                                            EmailNotificacionService emailService) {
        this.whatsappClient = whatsappClient;
        this.properties = properties;
        this.emailService = emailService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void avisar(SolicitudReservaCreadaEvent event) {
        String monto = "S/ " + event.montoEstimado().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String mensajeCliente = "Hola " + event.nombreCliente() + ", recibimos tu solicitud " + event.codigoSolicitud()
                + " para " + event.producto() + " (" + event.cantidad() + " unidad(es)). El monto es estimado: "
                + monto + ". Tu reserva queda vigente por 5 horas, hasta "
                + event.fechaExpiracion().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                + ". Paga con Yape al 910563151 o sigue las instrucciones de la página; la tienda verificará el abono.";
        String mensajeNegocio = "RESERVA PENDIENTE DE PAGO · " + event.codigoSolicitud() + " · " + event.nombreCliente()
                + " · Cliente: " + event.telefono() + " · Producto: " + event.producto() + " · Cantidad: "
                + event.cantidad() + " · Total estimado: " + monto + ". Contacta al cliente; no registres la venta "
                + "hasta verificar el pago. Vence: "
                + event.fechaExpiracion().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + ".";

        List<String> recipients = Arrays.stream(properties.getReservationRecipients().split("[,;\\s]+"))
                .map(value -> WhatsappPhoneNumber.normalizar(value, properties.getDefaultCountryCode()).orElse(null))
                .filter(value -> value != null).distinct().toList();

        if (!whatsappClient.estaListo()) {
            log.info("Simulación WhatsApp reserva {}: negocio={}, cliente={}", event.codigoSolicitud(), recipients,
                    event.aceptaContacto() ? event.telefono() : "sin autorización de contacto");
        } else {
            recipients.forEach(telefono -> enviarWhatsApp(telefono, "Nueva reserva pendiente de pago", mensajeNegocio, event.codigoSolicitud()));
            if (event.aceptaContacto()) {
                String telefonoCliente = WhatsappPhoneNumber.normalizar(event.telefono(), properties.getDefaultCountryCode()).orElse(null);
                if (telefonoCliente == null) {
                    log.warn("No se pudo enviar WhatsApp al cliente para la solicitud {}: teléfono inválido.", event.codigoSolicitud());
                } else {
                    enviarWhatsApp(telefonoCliente, "Solicitud de reserva recibida", mensajeCliente, event.codigoSolicitud());
                }
            }
        }

        if (event.aceptaContacto() && event.email() != null && !event.email().isBlank()) {
            emailService.enviarReserva(event.email(), event.codigoSolicitud(), mensajeCliente);
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void avisarPago(SolicitudReservaPagoEvent event) {
        List<String> recipients = Arrays.stream(properties.getReservationRecipients().split("[,;\\s]+"))
                .map(value -> WhatsappPhoneNumber.normalizar(value, properties.getDefaultCountryCode()).orElse(null))
                .filter(value -> value != null).distinct().toList();
        if (!whatsappClient.estaListo()) {
            log.info("Simulación WhatsApp pago reserva {}: negocio={}, cliente={}", event.codigoSolicitud(), recipients,
                    event.aceptaContacto() ? event.telefono() : "sin autorización de contacto");
        } else {
            recipients.forEach(telefono -> enviarWhatsApp(telefono, event.titulo(), event.mensajeNegocio(), event.codigoSolicitud()));
            if (event.aceptaContacto()) {
                WhatsappPhoneNumber.normalizar(event.telefono(), properties.getDefaultCountryCode())
                        .ifPresent(telefono -> enviarWhatsApp(telefono, event.titulo(), event.mensajeCliente(), event.codigoSolicitud()));
            }
        }
        if (event.aceptaContacto() && event.email() != null && !event.email().isBlank()) {
            emailService.enviarActualizacionReserva(event.email(), event.codigoSolicitud(), event.titulo(), event.mensajeCliente());
        }
    }

    private void enviarWhatsApp(String telefono, String titulo, String mensaje, String codigo) {
        try {
            whatsappClient.enviarPlantilla(telefono, titulo, mensaje);
        } catch (Exception error) {
            log.warn("No se pudo enviar WhatsApp para la solicitud {}: {}",
                    codigo, error.getClass().getSimpleName());
        }
    }
}
