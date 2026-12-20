package org.example.api.graphql.types;


import org.example.contract.dto.enums.StatusDelaEnum;


public record UpdateCaseInputGql(
        String title,
        String caseNumber,
        String description,
        Integer securityLevel,
        StatusDelaEnum status
) {}