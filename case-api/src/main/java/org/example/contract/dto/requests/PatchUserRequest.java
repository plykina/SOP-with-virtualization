package org.example.contract.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import org.example.contract.dto.enums.PositionEnum;

import java.time.LocalDate;

@Schema(description = "Частичное обновление пользователя (PATCH). Передайте только те поля, которые нужно изменить.")
public record PatchUserRequest(
        @Schema(description = "Новое имя автора", example = "Алексей")
        @Size(max = 100, message = "Имя не может превышать 100 символов")
        String firstName,

        @Schema(description = "Новая фамилия автора", example = "Толстой")
        @Size(max = 100, message = "Фамилия не может превышать 100 символов")
        String lastName,

        @Schema(description = "Новый email автора", example = "tolstoy@example.com")
        @Email(message = "Некорректный формат email")
        @Size(max = 255, message = "Email не может превышать 255 символов")
        String email,

        @Schema(description = "Новая должность пользователя", example = "CASE_OFFICER", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Должность не может быть пустой")
        PositionEnum position,

        @Schema(description = "Новая дата рождения автора", example = "1828-09-09")
        @Past(message = "Дата рождения должна быть в прошлом")
        LocalDate birthDate
) {
}
