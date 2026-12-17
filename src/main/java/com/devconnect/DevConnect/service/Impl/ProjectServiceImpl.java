package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        findDeveloper(developerId);
        return projectRepository.findByDeveloper(developerId).stream().map(ProjectResponseDTO::from).toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findDeveloper(request.getOwnerId());
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getTitle())) {
            throw new DuplicateResourceException("This owner already has a project with that title");
        }
        Project project = new Project();
        project.setOwner(owner);
        project.setProjectTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        project.setTechStack(skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = find(id);
        Developer owner = findDeveloper(request.getOwnerId());
        checkUnique(id, owner.getDeveloperId(), request.getTitle());

        project.setOwner(owner);
        project.setProjectTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        replaceTechStack(project, skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = find(id);
        Developer owner = request.getOwnerId() != null ? findDeveloper(request.getOwnerId()) : project.getOwner();
        String title = request.getTitle() != null ? request.getTitle() : project.getProjectTitle();
        checkUnique(id, owner.getDeveloperId(), title);

        // null (omitted or explicit) means "leave unchanged"
        project.setOwner(owner);
        project.setProjectTitle(title);
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(blankToNull(request.getGithubUrl()));
        if (request.getTechStack() != null) replaceTechStack(project, skillResolver.resolve(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project find(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private void checkUnique(Long projectId, Long ownerId, String title) {
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                ownerId, title, projectId)) {
            throw new DuplicateResourceException("This owner already has a project with that title");
        }
    }

    private void replaceTechStack(Project project, List<Skill> skills) {
        if (project.getTechStack() != null) project.getTechStack().clear();
        project.setTechStack(skills); // the entity's setter appends
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
