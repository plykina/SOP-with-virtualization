package org.example.contract.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.contract.dto.enums.StatusDelaEnum;
import org.example.contract.validation.ValidCaseNumber;

import java.time.LocalDate;

@Schema(description = "Частичное обновление дела (PATCH). Передайте только те поля, которые нужно изменить. "
        + "Непереданные поля остаются без изменений.")
public record PatchCaseRequest(
        @Schema(description = "Новое название дела", example = "Пропажа велосипеда", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 500, message = "Название не может превышать 500 символов")
        String title,
        @Schema(description = "Новый номер дела", example = "2024-001", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Номер дела не может быть пустым")
        @Size(max = 50, message = "Номер дела не может превышать 50 символов")
        @ValidCaseNumber
        String caseNumber,
        @Schema(description = "Новое описание дела", example = "Подробности загадочного происшествия...")
        @Size(max = 5000, message = "Описание не может превышать 5000 символов")
        String description,
        @Schema(description = "Новый статус дела", example = "OPEN")
        @NotNull(message = "Статус не может быть пустым")
        StatusDelaEnum status,
        @Schema(description = "Новвый уровень секретности (от 0 до 4)", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Уровень секретности не может быть пустым")
        @Min(value = 0, message = "Уровень секретности должен быть не меньше 0")
        @Max(value = 4, message = "Уровень секретности должен быть не больше 4")
        Integer securityLevel
        ) {
}
