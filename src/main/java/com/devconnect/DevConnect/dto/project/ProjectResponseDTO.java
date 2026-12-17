package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(
        Long id,
        String title,
        String description,
        String githubUrl,
        DeveloperSummaryDTO owner,
        List<String> techStack,
        LocalDateTime createdAt) {

    public static ProjectResponseDTO from(Project project) {
        List<String> techStack = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream().map(Skill::getName).sorted().toList();

        return new ProjectResponseDTO(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getDescription(),
                project.getGithubUrl(),
                new DeveloperSummaryDTO(project.getOwner().getDeveloperId(), project.getOwner().getName()),
                techStack,
                project.getCreatedAt());
    }
}
