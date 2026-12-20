package org.example.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.events.CaseEvent;
import org.example.events.EventEnvelope;
import org.example.events.EventMetadata;
import org.example.events.RoutingKeys;
import org.example.grpc.AccessCheckRequest;
import org.example.grpc.AccessCheckResponse;
import org.example.grpc.CaseAccessServiceGrpc;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.time.LocalDateTime;

@RestController
public class AccessController {
    private final CaseAccessServiceGrpc.CaseAccessServiceBlockingStub stub;
    private final ObjectMapper mapper;
    private final RestClient audit; private final RestClient notifications;
    public AccessController(CaseAccessServiceGrpc.CaseAccessServiceBlockingStub stub, ObjectMapper mapper, RestClient.Builder builder,
        @Value("${services.audit.url:http://localhost:8081}") String auditUrl, @Value("${services.notification.url:http://localhost:8084}") String notificationUrl) {
        this.stub=stub; this.mapper=mapper; this.audit=builder.clone().baseUrl(auditUrl).build(); this.notifications=builder.clone().baseUrl(notificationUrl).build();
    }
    @PostMapping("/api/access/check") public boolean check(@RequestBody JsonNode envelope) {
        JsonNode p=envelope.path("payload");
        AccessCheckRequest request=AccessCheckRequest.newBuilder().setCaseId(p.path("caseId").asLong()).setUserId(p.path("userId").asLong()).setCaseSecurityLevel(p.path("caseSecurityLevel").asInt()).setUserPosition(p.path("userPosition").asText()).build();
        AccessCheckResponse response=stub.withDeadlineAfter(5, java.util.concurrent.TimeUnit.SECONDS).checkAccess(request);
        CaseEvent result=response.getGranted()?new CaseEvent.AccessGranted(request.getCaseId(),request.getUserId(),true,LocalDateTime.now()):new CaseEvent.AccessDenied(request.getCaseId(),request.getUserId(),false,LocalDateTime.now());
        String type=response.getGranted()?RoutingKeys.ACCESS_GRANTED:RoutingKeys.ACCESS_DENIED;
        EventEnvelope<?> outgoing=EventEnvelope.wrap(result,"case-grpc-access-client",type);
        send(audit,"/api/audit/events",outgoing); send(notifications,"/api/notifications/events",outgoing); return response.getGranted();
    }
    private void send(RestClient c,String path,Object body) { try { c.post().uri(path).body(body).retrieve().toBodilessEntity(); } catch(Exception ignored) {} }
}
