package org.example.api.graphql.types;

import org.example.contract.dto.enums.PositionEnum;

import java.time.LocalDate;

public record UpdateUserInputGql (
        String firstName,
        String lastName,
        String email,
        PositionEnum position,
        LocalDate birthDate
) {}
