package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class CreateProjectRequestDTO {

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank
    @Size(max = 255)
    private String description;

    @URL
    private String githubUrl;

    @NotNull
    private Long ownerId;

    private List<@NotBlank @Size(max = 100) String> techStack;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public List<@NotBlank @Size(max = 100) String> getTechStack() { return techStack; }
    public void setTechStack(List<@NotBlank @Size(max = 100) String> techStack) { this.techStack = techStack; }
}
