package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public class PatchDeveloperRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    @Size(min = 2, max = 100)
    private String name;

    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    @Email
    @Size(max = 255)
    private String email;

    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$", message = "must be E.164, e.g. +919876543210")
    private String phoneNumber;

    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    @Size(max = 255)
    private String bio;

    @URL
    private String githubUrl;

    @URL
    private String linkedInUrl;

    @Min(0)
    @Max(60)
    private Double yearsOfExperience;

    private List<@NotBlank @Size(max = 100) String> skills;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }

    public String getLinkedInUrl() { return linkedInUrl; }
    public void setLinkedInUrl(String linkedInUrl) { this.linkedInUrl = linkedInUrl; }

    public Double getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Double yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }

    public List<@NotBlank @Size(max = 100) String> getSkills() { return skills; }
    public void setSkills(List<@NotBlank @Size(max = 100) String> skills) { this.skills = skills; }
}
