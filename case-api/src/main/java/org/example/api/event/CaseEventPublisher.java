package org.example.api.event;

import org.example.contract.dto.responses.CaseResponse;
import org.example.events.CaseEvent;
import org.example.events.EventEnvelope;
import org.example.events.RoutingKeys;
import org.springframework.stereotype.Component;

@Component
public class CaseEventPublisher {
    private final EventHttpClient client;
    public CaseEventPublisher(EventHttpClient client) { this.client = client; }
    public void publishCreated(CaseResponse c) {
        var event = new CaseEvent.Created(c.getId(), c.getTitle(), c.getCaseNumber(),
                c.getDescription(), c.getAssignedTo() == null ? null : c.getAssignedTo().getId(),
                c.getAssignedTo() == null ? "Неизвестен" : c.getAssignedTo().getFullName(),
                c.getSecurityLevel(), c.getStatus().name());
        var envelope = EventEnvelope.wrap(event, "case-api", RoutingKeys.CASE_CREATED);
        client.publish(envelope); client.enrich(envelope);
    }
    public void publishUpdated(CaseResponse c) {
        client.publish(EventEnvelope.wrap(new CaseEvent.Updated(c.getId(), c.getTitle(), c.getCaseNumber(), c.getSecurityLevel()), "case-api", RoutingKeys.CASE_UPDATED));
    }
    public void publishDeleted(Long id, String title) {
        client.publish(EventEnvelope.wrap(new CaseEvent.Deleted(id, title), "case-api", RoutingKeys.CASE_DELETED));
    }
}
