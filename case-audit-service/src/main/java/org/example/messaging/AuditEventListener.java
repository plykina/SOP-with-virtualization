package org.example.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.events.RoutingKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AuditEventListener {
    private static final Logger log = LoggerFactory.getLogger(AuditEventListener.class);
    private static final AtomicLong counter = new AtomicLong(1);
    private final List<AuditEntry> entries = new CopyOnWriteArrayList<>();
    private final ObjectMapper mapper;
    public AuditEventListener(ObjectMapper mapper) { this.mapper = mapper; }

    public void handleEvent(JsonNode root) {
        long seq = counter.getAndIncrement();
        JsonNode metadata = root.path("metadata");
        String eventId = metadata.path("eventId").asText();
        String eventType = metadata.path("eventType").asText();
        String source = metadata.path("source").asText();
        Instant timestamp = Instant.parse(metadata.path("timestamp").asText());
        Map<String,Object> payload = mapper.convertValue(root.path("payload"), Map.class);
        String description = buildDescription(eventType, payload);
        log.info("[AUDIT #{}] {} | {} | {}", seq, eventType, source, description);
        entries.add(new AuditEntry(eventId,eventType,source,timestamp,Instant.now(),description));
    }

    @SuppressWarnings("unchecked")
    private String buildDescription(String eventType, Object payload) {
        if (!(payload instanceof Map<?, ?> raw)) return "Неизвестное событие: " + eventType;
        var map = (Map<String,Object>) raw;
        return switch (eventType) {
            case RoutingKeys.USER_CREATED -> "Создан пользователь «" + map.get("fullName") + "»";
            case RoutingKeys.USER_UPDATED -> "Обновлен пользователь «" + map.get("fullName") + "»";
            case RoutingKeys.USER_DELETED -> "Удален пользователь «" + map.get("fullName") + "»";
            case RoutingKeys.CASE_CREATED -> String.format("Создано дело id=%d «%s» (номер: %s, следователь: %s, уровень секретности: %s, статус: %s)", toLong(map.get("caseId")), map.get("title"), map.get("caseNumber"), map.get("assignedToFullName"), map.get("securityLevel"), map.get("status"));
            case RoutingKeys.CASE_UPDATED -> "Обновлено дело «" + map.get("title") + "»";
            case RoutingKeys.CASE_DELETED -> "Удалено дело «" + map.get("title") + "»";
            case RoutingKeys.CASE_ENRICHED -> String.format("Дело обогащено id=%d «%s», улик: %d, подозреваемый: %s, готовность: %.1f", toLong(map.get("caseId")), map.get("title"), map.get("evidence") instanceof List<?> l ? l.size() : 0, map.get("mainSuspect"), toDouble(map.get("degreeReadiness")));
            case RoutingKeys.ACCESS_REQUESTED -> String.format("Запрос доступа: дело id=%d, пользователь id=%d, уровень секретности=%s, должность=%s", toLong(map.get("caseId")), toLong(map.get("userId")), map.get("caseSecurityLevel"), map.get("userPosition"));
            case RoutingKeys.ACCESS_GRANTED -> String.format("Доступ разрешён: дело id=%d, пользователь id=%d", toLong(map.get("caseId")), toLong(map.get("userId")));
            case RoutingKeys.ACCESS_DENIED -> String.format("Доступ запрещён: дело id=%d, пользователь id=%d", toLong(map.get("caseId")), toLong(map.get("userId")));
            default -> "Неизвестное событие: " + eventType;
        };
    }
    private long toLong(Object v) { try { return v == null ? 0 : Long.parseLong(v.toString()); } catch(Exception e) { return 0; } }
    private double toDouble(Object v) { try { return v == null ? 0 : Double.parseDouble(v.toString()); } catch(Exception e) { return 0; } }
    public List<AuditEntry> getEntries() { return List.copyOf(entries); }
    public record AuditEntry(String eventId,String eventType,String source,Instant eventTimestamp,Instant receivedAt,String description) {}
}
