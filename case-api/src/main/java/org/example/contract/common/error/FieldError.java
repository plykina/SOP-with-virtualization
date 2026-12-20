package org.example.contract.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record FieldError(
        String field,
        Object rejectedValue,
        String message
) {
}
