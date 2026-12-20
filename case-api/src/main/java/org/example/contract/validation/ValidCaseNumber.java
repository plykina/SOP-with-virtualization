package org.example.contract.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = CaseNumberValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCaseNumber {

    String message() default "Некорректный номер дела. Ожидаемый формат: ГГГГ-XXX (например, 2024-001)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}