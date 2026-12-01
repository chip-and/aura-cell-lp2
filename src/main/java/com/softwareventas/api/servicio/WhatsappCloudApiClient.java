package com.softwareventas.api.servicio;

import com.softwareventas.api.configuracion.WhatsappProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class WhatsappCloudApiClient {
    private final RestClient restClient;
    private final WhatsappProperties properties;

    public WhatsappCloudApiClient(RestClient.Builder builder, WhatsappProperties properties) {
        this.restClient = builder.build();
        this.properties = properties;
    }

    public boolean estaListo() { return properties.isEnabled() && properties.isConfigured(); }

    public void enviarPlantilla(String telefono, String titulo, String mensaje) {
        if (!estaListo()) return;

        Map<String, Object> template = Map.of(
            "name", properties.getTemplateName(),
            "language", Map.of("code", properties.getTemplateLanguage()),
            "components", List.of(Map.of(
                "type", "body",
                "parameters", List.of(
                    Map.of("type", "text", "text", titulo),
                    Map.of("type", "text", "text", mensaje)
                )
            ))
        );
        Map<String, Object> payload = Map.of(
            "messaging_product", "whatsapp",
            "recipient_type", "individual",
            "to", telefono,
            "type", "template",
            "template", template
        );

        restClient.post()
            .uri("https://graph.facebook.com/{version}/{phoneNumberId}/messages",
                properties.getApiVersion(), properties.getPhoneNumberId())
            .headers(headers -> headers.setBearerAuth(properties.getAccessToken()))
            .body(payload)
            .retrieve()
            .toBodilessEntity();
    }
}
