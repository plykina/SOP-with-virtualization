package org.example.contract.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class CaseNumberValidator implements ConstraintValidator<ValidCaseNumber, String> {

    // Формат: 4 цифры (год) + дефис + от 1 до 5 цифр
    // Примеры: 2024-001, 2023-12345, 2025-7
    private static final Pattern CASE_NUMBER_PATTERN = Pattern.compile("^\\d{4}-\\d{1,5}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return CASE_NUMBER_PATTERN.matcher(value).matches();
    }
}