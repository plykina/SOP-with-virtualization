package org.example.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.events.*;
import org.example.websocket.NotificationWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EventNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EventNotificationListener.class);
    private final NotificationWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper;
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();

    public EventNotificationListener(NotificationWebSocketHandler webSocketHandler, ObjectMapper objectMapper) {
        this.webSocketHandler = webSocketHandler;
        this.objectMapper = objectMapper;
    }

    public void handleEvent(JsonNode root) {
        try {
            if (root == null || !root.has("metadata")) {
                log.warn("Некорректное сообщение: отсутствует metadata");
                return;
            }
            JsonNode metaNode = root.get("metadata");
            EventMetadata metadata = objectMapper.convertValue(metaNode, EventMetadata.class);

            if (!processedEventIds.add(metadata.eventId())) {
                log.warn("Дубликат уведомления пропущен: eventId={}", metadata.eventId());
                return;
            }

            JsonNode payloadNode = root.get("payload");
            String title = buildTitle(metadata.eventType());
            String description = buildDescription(metadata.eventType(), payloadNode);
            String icon = resolveIcon(metadata.eventType());
            String level = resolveLevel(metadata.eventType());

            NotificationPayload notification = new NotificationPayload(
                    "NOTIFICATION",
                    metadata.eventId(),
                    metadata.eventType(),
                    title,
                    description,
                    icon,
                    level,
                    metadata.source(),
                    metadata.timestamp().toString(),
                    Instant.now().toString()
            );

            String json = objectMapper.writeValueAsString(notification);
            webSocketHandler.broadcast(json);

            log.info("[NOTIFY] {} | {} (клиентов: {})",
                    metadata.eventType(), description, webSocketHandler.getActiveConnectionCount());

        } catch (Exception e) {
            log.error("Ошибка обработки события для уведомлений: {}", e.getMessage(), e);
            throw new RuntimeException("Не удалось обработать событие", e);
        }
    }

    private String buildTitle(String eventType) {
        return switch (eventType) {
            case RoutingKeys.CASE_CREATED -> "Новое дело";
            case RoutingKeys.CASE_UPDATED -> "Дело обновлено";
            case RoutingKeys.CASE_DELETED -> "Дело удалено";
            case RoutingKeys.CASE_ENRICHED -> "Аналитика дела";
            case RoutingKeys.ACCESS_REQUESTED -> "Запрос доступа";
            case RoutingKeys.ACCESS_GRANTED -> "Доступ разрешён";
            case RoutingKeys.ACCESS_DENIED -> "Доступ запрещён";
            case RoutingKeys.USER_CREATED -> "Новый пользователь";
            case RoutingKeys.USER_UPDATED -> "Пользователь обновлён";
            case RoutingKeys.USER_DELETED -> "Пользователь удалён";
            default -> "Событие: " + eventType;
        };
    }

    private String buildDescription(String eventType, JsonNode payload) {
        try {
            switch (eventType) {
                case RoutingKeys.CASE_CREATED: {
                    CaseEvent.Created e = objectMapper.convertValue(payload, CaseEvent.Created.class);
                    return String.format("Создано дело «%s» (№%s), уровень секретности %d, статус %s",
                            e.title(), e.caseNumber(), e.securityLevel(), e.status());
                }
                case RoutingKeys.CASE_UPDATED: {
                    CaseEvent.Updated e = objectMapper.convertValue(payload, CaseEvent.Updated.class);
                    return String.format("Обновлено дело id=%d «%s»", e.caseId(), e.title());
                }
                case RoutingKeys.CASE_DELETED: {
                    CaseEvent.Deleted e = objectMapper.convertValue(payload, CaseEvent.Deleted.class);
                    return String.format("Удалено дело id=%d «%s»", e.caseId(), e.title());
                }
                case RoutingKeys.CASE_ENRICHED: {
                    CaseEvent.Enriched e = objectMapper.convertValue(payload, CaseEvent.Enriched.class);
                    return String.format("Дело «%s» — улик: %d, подозреваемый: %s, готовность: %.1f%%",
                            e.title(), e.evidence().length, e.mainSuspect(), e.degreeReadiness());
                }
                case RoutingKeys.ACCESS_REQUESTED: {
                    CaseEvent.AccessRequested e = objectMapper.convertValue(payload, CaseEvent.AccessRequested.class);
                    return String.format("Пользователь id=%d запрашивает доступ к делу id=%d (уровень секретности %d, должность %s)",
                            e.userId(), e.caseId(), e.caseSecurityLevel(), e.userPosition());
                }
                case RoutingKeys.ACCESS_GRANTED: {
                    CaseEvent.AccessGranted e = objectMapper.convertValue(payload, CaseEvent.AccessGranted.class);
                    return String.format("Пользователь id=%d получил доступ к делу id=%d.",
                            e.userId(), e.caseId());
                }
                case RoutingKeys.ACCESS_DENIED: {
                    CaseEvent.AccessDenied e = objectMapper.convertValue(payload, CaseEvent.AccessDenied.class);
                    return String.format("Пользователь id=%d НЕ получил доступ к делу id=%d.",
                            e.userId(), e.caseId());
                }
                case RoutingKeys.USER_CREATED: {
                    UserEvent.Created e = objectMapper.convertValue(payload, UserEvent.Created.class);
                    return String.format("Создан пользователь «%s» (должность: %s)", e.fullName(), e.position());
                }
                case RoutingKeys.USER_UPDATED: {
                    UserEvent.Updated e = objectMapper.convertValue(payload, UserEvent.Updated.class);
                    return String.format("Обновлён пользователь id=%d", e.userId());
                }
                case RoutingKeys.USER_DELETED: {
                    UserEvent.Deleted e = objectMapper.convertValue(payload, UserEvent.Deleted.class);
                    return String.format("Удалён пользователь id=%d «%s»", e.userId(), e.fullName());
                }
                default:
                    return "Неизвестное событие: " + eventType;
            }
        } catch (Exception e) {
            log.error("Ошибка парсинга события {}: {}", eventType, e.getMessage());
            return "Ошибка парсинга события " + eventType;
        }
    }

    private String resolveIcon(String eventType) {
        return switch (eventType) {
            case RoutingKeys.CASE_CREATED -> "case-plus";
            case RoutingKeys.CASE_UPDATED -> "case-edit";
            case RoutingKeys.CASE_DELETED -> "case-remove";
            case RoutingKeys.CASE_ENRICHED -> "analytics";
            case RoutingKeys.ACCESS_REQUESTED -> "access-request";
            case RoutingKeys.ACCESS_GRANTED -> "access-granted";
            case RoutingKeys.ACCESS_DENIED -> "access-denied";
            case RoutingKeys.USER_CREATED -> "user-plus";
            case RoutingKeys.USER_UPDATED -> "user-edit";
            case RoutingKeys.USER_DELETED -> "user-remove";
            default -> "bell";
        };
    }

    private String resolveLevel(String eventType) {
        return switch (eventType) {
            case RoutingKeys.CASE_DELETED, RoutingKeys.ACCESS_DENIED -> "warning";
            case RoutingKeys.CASE_ENRICHED, RoutingKeys.ACCESS_GRANTED -> "info";
            default -> "success";
        };
    }

    record NotificationPayload(
            String type,
            String eventId,
            String eventType,
            String title,
            String description,
            String icon,
            String level,
            String source,
            String eventTimestamp,
            String receivedAt
    ) {}
}