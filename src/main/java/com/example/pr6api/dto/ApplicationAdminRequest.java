package com.example.pr6api.dto;

import jakarta.validation.constraints.NotNull;

public class ApplicationAdminRequest {
    @NotNull(message = "Выберите пользователя")
    private Long userId;
    @NotNull(message = "Выберите стажировку")
    private Long internshipId;
    private String status = "pending";

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getInternshipId() { return internshipId; }
    public void setInternshipId(Long internshipId) { this.internshipId = internshipId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
