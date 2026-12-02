package com.example.pr6api.dto;

public class FavoriteResponse {
    private Long id;
    private String username;
    private String internshipTitle;

    public FavoriteResponse() {}

    public FavoriteResponse(Long id, String username, String internshipTitle) {
        this.id = id;
        this.username = username;
        this.internshipTitle = internshipTitle;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getInternshipTitle() { return internshipTitle; }
    public void setInternshipTitle(String internshipTitle) { this.internshipTitle = internshipTitle; }
}