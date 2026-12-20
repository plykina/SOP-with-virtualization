package org.example.contract.dto;

import jakarta.validation.constraints.NotNull;

public class AccessRequestDto {
    @NotNull
    private Long caseId;

    @NotNull
    private Long userId;

    // геттеры и сеттеры
    public Long getCaseId() { return caseId; }
    public void setCaseId(Long caseId) { this.caseId = caseId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
