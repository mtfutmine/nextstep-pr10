package com.example.pr6api.dto;

import jakarta.validation.constraints.NotBlank;

public class NamedEntityRequest {
    @NotBlank(message = "Введите название")
    private String name;

    public NamedEntityRequest() {}
    public NamedEntityRequest(String name) { this.name = name; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
