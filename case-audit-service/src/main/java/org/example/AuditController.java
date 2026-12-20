package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.messaging.AuditEventListener;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class AuditController {
    private final AuditEventListener auditService;
    public AuditController(AuditEventListener auditService) { this.auditService = auditService; }
    @GetMapping("/api/audit") public List<AuditEventListener.AuditEntry> getAudit() { return auditService.getEntries(); }
    @PostMapping("/api/audit/events") public void receiveEvent(@RequestBody JsonNode event) { auditService.handleEvent(event); }
}
