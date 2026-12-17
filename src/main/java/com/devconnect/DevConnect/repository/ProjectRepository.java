package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(Long developerId, String projectTitle);

    boolean existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long developerId, String projectTitle, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Project> findBySkill(@Param("skill") String skill);

    // Projects the developer owns or is a member of
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m LEFT JOIN m.developer d "
            + "WHERE p.owner.developerId = :developerId OR d.developerId = :developerId")
    List<Project> findByDeveloper(@Param("developerId") Long developerId);
}
