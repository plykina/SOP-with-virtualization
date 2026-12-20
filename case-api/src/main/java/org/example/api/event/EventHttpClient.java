package org.example.api.event;

import org.example.events.EventEnvelope;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EventHttpClient {
    private static final Logger log = LoggerFactory.getLogger(EventHttpClient.class);
    private final RestClient audit;
    private final RestClient notifications;
    private final RestClient enrichment;
    private final RestClient access;

    public EventHttpClient(
            RestClient.Builder builder,
            @Value("${services.audit.url:http://localhost:8081}") String auditUrl,
            @Value("${services.notification.url:http://localhost:8084}") String notificationUrl,
            @Value("${services.enrichment.url:http://localhost:8085}") String enrichmentUrl,
            @Value("${services.access.url:http://localhost:8082}") String accessUrl) {
        this.audit = builder.clone().baseUrl(auditUrl).build();
        this.notifications = builder.clone().baseUrl(notificationUrl).build();
        this.enrichment = builder.clone().baseUrl(enrichmentUrl).build();
        this.access = builder.clone().baseUrl(accessUrl).build();
    }

    public void publish(EventEnvelope<?> event) {
        post(audit, "/api/audit/events", event, "audit");
        post(notifications, "/api/notifications/events", event, "notifications");
    }

    public void enrich(EventEnvelope<?> event) { post(enrichment, "/api/enrichment/cases", event, "enrichment"); }
    public boolean checkAccess(EventEnvelope<?> event) {
        try {
            Boolean result = access.post().uri("/api/access/check").body(event).retrieve().body(Boolean.class);
            return Boolean.TRUE.equals(result);
        } catch (Exception ex) {
            log.error("Сервис проверки доступа недоступен: {}", ex.getMessage());
            return false;
        }
    }
    private void post(RestClient client, String path, Object body, String service) {
        try { client.post().uri(path).body(body).retrieve().toBodilessEntity(); }
        catch (Exception ex) { log.error("Не удалось отправить событие в {}: {}", service, ex.getMessage()); }
    }
}
