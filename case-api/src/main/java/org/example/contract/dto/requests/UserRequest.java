package org.example.contract.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.contract.dto.enums.PositionEnum;

import java.time.LocalDate;

@Schema(description = "Запрос на создание или полное обновление пользователя")
public record UserRequest(
        @Schema(description = "Имя пользователя", example = "Лев", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Имя пользователя не может быть пустым")
        @Size(max = 100, message = "Имя не может превышать 100 символов")
        String firstName,

        @Schema(description = "Фамилия пользователя", example = "Толстой", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Фамилия пользователя не может быть пустой")
        @Size(max = 100, message = "Фамилия не может превышать 100 символов")
        String lastName,

        @Schema(description = "Email пользователя", example = "tolstoy@example.com")
        @Email(message = "Некорректный формат email")
        @Size(max = 255, message = "Email не может превышать 255 символов")
        String email,

        @Schema(description = "Должность пользователя", example = "INVESTIGATOR", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Должность не может быть пустой")
        PositionEnum position,

        @Schema(description = "Дата рождения пользователя", example = "1828-09-09")
        @Past(message = "Дата рождения должна быть в прошлом")
        LocalDate birthDate
) {
}
