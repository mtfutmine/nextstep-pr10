package com.example.pr6api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CompanyRequest {
    @NotBlank(message = "Введите название")
    private String name;
    @NotNull(message = "Выберите город")
    private Long cityId;

    public CompanyRequest() {}
    public CompanyRequest(String name, Long cityId) { this.name = name; this.cityId = cityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCityId() { return cityId; }
    public void setCityId(Long cityId) { this.cityId = cityId; }
}
