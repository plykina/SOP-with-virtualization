package edu.rutmiit.studyplanner.study_planner.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.example.contract.common.error.FieldError;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String type,
        String title,
        String detail,
        String instance,
        Instant timestamp,
        List<FieldError> fieldErrors
) {
}
