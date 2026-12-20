package org.example.contract.dto.responses;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.example.contract.dto.enums.StatusDelaEnum;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Relation(collectionRelation = "courses", itemRelation = "course")
public class CaseResponse extends RepresentationModel<CaseResponse> {
    @Schema(description = "Уникальный идентификатор дела", example = "1")
    private final Long id;

    @Schema(description = "Название дела", example = "Пропажа велосипеда")
    private final String title;

    @Schema(description = "Номер дела", example = "2024-001")
    private final String caseNumber;

    @Schema(description = "Описание дела")
    private final String description;

    @Schema(description = "Уровень секретности (0-4)", example = "2")
    private final Integer securityLevel;

    @Schema(description = "Ведущий дело")
    private final UserResponse assignedTo;

    @Schema(description = "Статус дела", example = "IN_PROGRESS")
    private final StatusDelaEnum status;

    @Schema(description = "Дата создания дела")
    private final LocalDate createdAt;

    @Schema(description = "Список улик")
    private final List<String> evidenceList;

    @Schema(description = "Главный подозреваемый")
    private final String primarySuspect;

    @Schema(description = "Уровень готовности дела (вычисляется gRPC-сервисом)", example = "85.5")
    private final Double readinessScore;
}
