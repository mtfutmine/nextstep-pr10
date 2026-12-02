package com.example.pr6api.dto;

import java.time.LocalDateTime;

public class ApplicationResponse {
    private Long id;
    private String username;
    private String internshipTitle;
    private String status;
    private LocalDateTime applicationDate;

    public ApplicationResponse() {}

    public ApplicationResponse(Long id, String username, String internshipTitle, String status, LocalDateTime applicationDate) {
        this.id = id;
        this.username = username;
        this.internshipTitle = internshipTitle;
        this.status = status;
        this.applicationDate = applicationDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getInternshipTitle() { return internshipTitle; }
    public void setInternshipTitle(String internshipTitle) { this.internshipTitle = internshipTitle; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDateTime applicationDate) { this.applicationDate = applicationDate; }
}