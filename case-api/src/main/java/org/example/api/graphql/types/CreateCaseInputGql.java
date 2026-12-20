package org.example.api.graphql.types;


import org.example.contract.dto.enums.StatusDelaEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;
public record CreateCaseInputGql(
        String title,
        String caseNumber,
        String description,
        Integer securityLevel,
        String assignedToId,
        StatusDelaEnum status,
        LocalDate createdAt
) {}
