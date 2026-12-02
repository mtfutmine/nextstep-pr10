package com.example.pr6api.dto;

public class UserResponse {
    private Long id;
    private String username;
    private String roleName;
    private String companyName;
    private String resumeLink;

    public UserResponse() {}

    public UserResponse(Long id, String username, String roleName, String companyName, String resumeLink) {
        this.id = id;
        this.username = username;
        this.roleName = roleName;
        this.companyName = companyName;
        this.resumeLink = resumeLink;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getResumeLink() { return resumeLink; }
    public void setResumeLink(String resumeLink) { this.resumeLink = resumeLink; }
}