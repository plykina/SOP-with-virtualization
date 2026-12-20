package org.example.contract.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.contract.dto.enums.StatusDelaEnum;
import org.example.contract.validation.ValidCaseNumber;

import java.time.LocalDate;
import java.util.List;

public record CaseRequest(
        @Schema(description = "Название дела", example = "Пропажа велосипеда", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 200, message = "Название не может превышать 500 символов")
        String title,

        @Schema(description = "Номер дела", example = "2024-001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Номер дела не может быть пустым")
        @ValidCaseNumber
        String caseNumber,
        @Schema(description = "Описание дела", example = "Подробности загадочного происшествия...")
        @Size(max = 5000, message = "Описание не может превышать 5000 символов")
        String description,
        @Schema(description = "Уровень секретности (от 0 до 4)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Уровень секретности не может быть пустым")
        @Min(value = 0, message = "Уровень секретности должен быть не меньше 0")
        @Max(value = 4, message = "Уровень секретности должен быть не больше 4")
        Integer securityLevel,
        @Schema(description = "ID следователя, ведущего дело", example = "2")
        @NotNull(message = "ID следователя не может быть пустым")
        Long assignedToId,

        @Schema(description = "Статус дела", example = "IN_PROGRESS")
        @NotNull(message = "Статус не может быть пустым")
        StatusDelaEnum status,

        @Schema(description = "Дата создания дела", example = "2026-05-09")
        @Past(message = "Дата должна быть в прошлом")
        LocalDate createdAt,


        @Schema(description = "Список улик", example = "[\"Отпечатки пальцев\", \"Видеозапись с камеры\"]")
        List<String> evidenceList,

        @Schema(description = "Главный подозреваемый", example = "Джон Доу")
        String primarySuspect
        ) {
}
