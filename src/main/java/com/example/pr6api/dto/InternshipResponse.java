package com.example.pr6api.dto;

public class InternshipResponse {
    private Long id;
    private String title;
    private String companyName;
    private String cityName;
    private String directionName;
    private Integer salary;
    private String description;

    public InternshipResponse() {}

    public InternshipResponse(Long id, String title, String companyName, String cityName, String directionName, Integer salary, String description) {
        this.id = id;
        this.title = title;
        this.companyName = companyName;
        this.cityName = cityName;
        this.directionName = directionName;
        this.salary = salary;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    public String getDirectionName() { return directionName; }
    public void setDirectionName(String directionName) { this.directionName = directionName; }
    public Integer getSalary() { return salary; }
    public void setSalary(Integer salary) { this.salary = salary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}