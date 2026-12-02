package com.example.pr6api.dto;

import jakarta.validation.constraints.*;

public class InternshipRequest {
    @NotBlank(message = "Title is required")
    private String title;
    @NotNull(message = "Company ID is required")
    private Long companyId;
    @NotNull(message = "City ID is required")
    private Long cityId;
    @NotNull(message = "Direction ID is required")
    private Long directionId;
    @Min(value = 0, message = "Salary must be positive")
    private Integer salary;
    private String description;

    public InternshipRequest() {}

    public InternshipRequest(String title, Long companyId, Long cityId, Long directionId, Integer salary, String description) {
        this.title = title;
        this.companyId = companyId;
        this.cityId = cityId;
        this.directionId = directionId;
        this.salary = salary;
        this.description = description;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }
    public Long getDirectionId() { return directionId; }
    public void setDirectionId(Long directionId) { this.directionId = directionId; }
    public Integer getSalary() { return salary; }
    public void setSalary(Integer salary) { this.salary = salary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}