package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.listener.EventNotificationListener;
import org.springframework.web.bind.annotation.*;

@RestController
public class NotificationController {
    private final EventNotificationListener listener;
    public NotificationController(EventNotificationListener listener) { this.listener = listener; }
    @PostMapping("/api/notifications/events") public void receive(@RequestBody JsonNode event) { listener.handleEvent(event); }
}
