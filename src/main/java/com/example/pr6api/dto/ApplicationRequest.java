package com.example.pr6api.dto;

import jakarta.validation.constraints.NotNull;

public class ApplicationRequest {
    @NotNull(message = "User ID is required")
    private Long userId;
    @NotNull(message = "Internship ID is required")
    private Long internshipId;

    public ApplicationRequest() {}

    public ApplicationRequest(Long userId, Long internshipId) {
        this.userId = userId;
        this.internshipId = internshipId;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getInternshipId() { return internshipId; }
    public void setInternshipId(Long internshipId) { this.internshipId = internshipId; }
}