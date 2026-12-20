package org.example.api.event;

import org.example.contract.dto.responses.CaseResponse;
import org.example.contract.dto.responses.UserResponse;
import org.example.events.CaseEvent;
import org.example.events.EventEnvelope;
import org.example.events.RoutingKeys;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class AccessEventPublisher {
    private final EventHttpClient client;
    public AccessEventPublisher(EventHttpClient client) { this.client = client; }
    public boolean publishAccessRequested(CaseResponse c, UserResponse u) {
        var event = new CaseEvent.AccessRequested(c.getId(),u.getId(),c.getTitle(),c.getCaseNumber(),c.getDescription(),c.getSecurityLevel(),c.getStatus().name(),c.getAssignedTo()==null?null:c.getAssignedTo().getId(),c.getSecurityLevel(),u.getPosition().name(), LocalDateTime.now());
        var envelope = EventEnvelope.wrap(event,"case-api", RoutingKeys.ACCESS_REQUESTED);
        client.publish(envelope);
        return client.checkAccess(envelope);
    }
}
