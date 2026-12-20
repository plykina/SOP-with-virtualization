package org.example.web;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.analyze.AnalyzeCaseRequest;
import org.example.analyze.CaseAnalyticsGrpc;
import org.example.analyze.CaseAnalysisResponse;
import org.example.client.CitizenClient;
import org.example.client.UserResponse;
import org.example.events.CaseEvent;
import org.example.events.EventEnvelope;
import org.example.events.RoutingKeys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@RestController
public class EnrichmentController {
    private final CaseAnalyticsGrpc.CaseAnalyticsBlockingStub stub; private final CitizenClient citizens;
    private final RestClient audit; private final RestClient notifications;
    public EnrichmentController(CaseAnalyticsGrpc.CaseAnalyticsBlockingStub stub,CitizenClient citizens,RestClient.Builder builder,
      @Value("${services.audit.url:http://localhost:8081}") String auditUrl,@Value("${services.notification.url:http://localhost:8084}") String notificationUrl) {
      this.stub=stub; this.citizens=citizens; this.audit=builder.clone().baseUrl(auditUrl).build(); this.notifications=builder.clone().baseUrl(notificationUrl).build();
    }
    @PostMapping("/api/enrichment/cases") public void enrich(@RequestBody JsonNode envelope) {
      JsonNode p=envelope.path("payload"); long id=p.path("caseId").asLong(); String title=p.path("title").asText();
      AnalyzeCaseRequest request=AnalyzeCaseRequest.newBuilder().setCaseId(id).setTitle(title).setDescription(p.path("description").asText("")).setStatus(p.path("status").asText("")).setPriority(p.path("securityLevel").asInt()).setDeadline("").setInvestigatorId(p.path("assignedTo").asLong()).build();
      CaseAnalysisResponse result=stub.withDeadlineAfter(5,TimeUnit.SECONDS).analyzeCase(request);
      int n=ThreadLocalRandom.current().nextInt(1,6); String[] evidence=new String[n]; for(int i=0;i<n;i++) evidence[i]="Улика "+(i+1);
      String suspect="Неизвестно"; UserResponse citizen=citizens.getRandomCitizen(); if(citizen!=null) suspect=citizen.getFullName();
      CaseEvent.Enriched enriched=new CaseEvent.Enriched(result.getCaseId(),title,evidence,suspect,result.getReadinessScore());
      EventEnvelope<?> out=EventEnvelope.wrap(enriched,"case-grpc-enrichment-client",RoutingKeys.CASE_ENRICHED);
      send(audit,"/api/audit/events",out); send(notifications,"/api/notifications/events",out);
    }
    private void send(RestClient c,String path,Object body) { try { c.post().uri(path).body(body).retrieve().toBodilessEntity(); } catch(Exception ex) { } }
}
