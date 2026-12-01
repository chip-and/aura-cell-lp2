package com.softwareventas.api.configuracion;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.whatsapp")
public class WhatsappProperties {
    private boolean enabled;
    private String apiVersion = "v23.0";
    private String phoneNumberId;
    private String accessToken;
    private String templateName;
    private String templateLanguage = "es";
    private String defaultCountryCode = "51";
    private String reservationRecipients = "";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getApiVersion() { return apiVersion; }
    public void setApiVersion(String apiVersion) { this.apiVersion = apiVersion; }
    public String getPhoneNumberId() { return phoneNumberId; }
    public void setPhoneNumberId(String phoneNumberId) { this.phoneNumberId = phoneNumberId; }
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public String getTemplateLanguage() { return templateLanguage; }
    public void setTemplateLanguage(String templateLanguage) { this.templateLanguage = templateLanguage; }
    public String getDefaultCountryCode() { return defaultCountryCode; }
    public void setDefaultCountryCode(String defaultCountryCode) { this.defaultCountryCode = defaultCountryCode; }
    public String getReservationRecipients() { return reservationRecipients; }
    public void setReservationRecipients(String reservationRecipients) { this.reservationRecipients = reservationRecipients; }

    public boolean isConfigured() {
        return hasText(apiVersion) && hasText(phoneNumberId) && hasText(accessToken)
            && hasText(templateName) && hasText(templateLanguage);
    }

    private boolean hasText(String value) { return value != null && !value.isBlank(); }
}
