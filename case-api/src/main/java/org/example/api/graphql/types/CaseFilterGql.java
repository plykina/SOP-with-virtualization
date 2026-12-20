package org.example.api.graphql.types;

import java.time.LocalDateTime;
public record CaseFilterGql(
        String userId,
        String caseNumber,
        LocalDateTime createdAt,
        String titleSearch
) {}