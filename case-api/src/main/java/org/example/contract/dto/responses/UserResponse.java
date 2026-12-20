package org.example.contract.dto.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.example.contract.dto.enums.PositionEnum;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "students", itemRelation = "student")
public class UserResponse extends RepresentationModel<UserResponse> {
    @Schema(description = "Уникальный идентификатор пользователя", example = "1")
    private final Long id;

    @Schema(description = "Имя пользователя", example = "Лев")
    private final String firstName;

    @Schema(description = "Фамилия пользователя", example = "Толстой")
    private final String lastName;

    @Schema(description = "Полное имя (firstName + lastName)", example = "Лев Толстой")
    private final String fullName;

    @Schema(description = "Email пользователя", example = "tolstoy@example.com")
    private final String email;

    @Schema(description = "Должность пользователя", example = "INVESTIGATOR")
    private final PositionEnum position;

    @Schema(description = "Дата рождения пользователя", example = "1828-09-09")
    private final LocalDate birthDate;

    @Schema(description = "Количество дел, к которым у пользователя есть доступ", example = "5")
    private final Long accessibleCasesCount;
}
