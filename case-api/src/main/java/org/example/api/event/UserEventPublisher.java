package org.example.api.event;

import org.example.contract.dto.responses.UserResponse;
import org.example.events.EventEnvelope;
import org.example.events.RoutingKeys;
import org.example.events.UserEvent;
import org.springframework.stereotype.Component;

@Component
public class UserEventPublisher {
    private final EventHttpClient client;
    public UserEventPublisher(EventHttpClient client) { this.client = client; }
    public void publishCreated(UserResponse u) { client.publish(EventEnvelope.wrap(new UserEvent.Created(u.getId(),u.getFirstName(),u.getLastName(),u.getFullName(),u.getPosition().name()), "case-api", RoutingKeys.USER_CREATED)); }
    public void publishUpdated(UserResponse u) { client.publish(EventEnvelope.wrap(new UserEvent.Updated(u.getId(),u.getFirstName(),u.getLastName(),u.getFullName(),u.getPosition().name()), "case-api", RoutingKeys.USER_UPDATED)); }
    public void publishDeleted(UserResponse u, int count) { client.publish(EventEnvelope.wrap(new UserEvent.Deleted(u.getId(),u.getFullName(),count), "case-api", RoutingKeys.USER_DELETED)); }
}
