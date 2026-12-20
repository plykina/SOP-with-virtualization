package org.example.events;

import java.time.LocalDateTime;

public sealed interface CaseEvent {
    record Created(
            Long caseId,
            String title,
            String caseNumber,
            String description,
            Long assignedTo,
            String assignedToFullName,
            Integer securityLevel,
            String status
    ) implements CaseEvent {}

    record Updated(
            Long caseId,
            String title,
            String caseNumber,
            Integer securityLevel
    ) implements CaseEvent {}

    record Deleted(
            Long caseId,
            String title
    ) implements CaseEvent {}

    record Enriched(
            Long caseId,
            String title,
            String[] evidence,
            String mainSuspect,
            double degreeReadiness
    ) implements CaseEvent {}

    record AccessRequested(
            Long caseId,
            Long userId,
            String title,
            String caseNumber,
            String description,
            Integer securityLevel,
            String status,
            Long assignedToId,
            Integer caseSecurityLevel,
            String userPosition,
            LocalDateTime timestamp
    ) implements CaseEvent {}

    record AccessGranted(
            Long caseId,
            Long userId,
            boolean granted,             // всегда true
            LocalDateTime timestamp
    ) implements CaseEvent {}

    record AccessDenied(
            Long caseId,
            Long userId,
            boolean granted,             // всегда false
            LocalDateTime timestamp
    ) implements CaseEvent {}

}
