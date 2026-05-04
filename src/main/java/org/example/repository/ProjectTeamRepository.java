package org.example.repository;

import org.example.model.ProjectTeam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectTeamRepository extends JpaRepository<ProjectTeam, Long> {
    List<ProjectTeam> findByProjectId(Long projectId);
    boolean existsByProjectIdAndConstructorId(Long projectId, Long constructorId);
}
