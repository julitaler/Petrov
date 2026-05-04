package org.example.service;

import org.example.model.Project;
import org.example.model.ProjectTeam;
import org.example.model.TeamRole;
import org.example.model.User;
import org.example.repository.ProjectTeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectTeamService {

    private final ProjectTeamRepository teamRepository;

    public ProjectTeamService(ProjectTeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    public ProjectTeam addMember(Project project, User constructor, TeamRole teamRole) {
        if (teamRepository.existsByProjectIdAndConstructorId(project.getId(), constructor.getId())) {
            throw new IllegalArgumentException("Этот конструктор уже в команде проекта");
        }
        ProjectTeam member = new ProjectTeam();
        member.setProject(project);
        member.setConstructor(constructor);
        member.setTeamRole(teamRole);
        return teamRepository.save(member);
    }

    public void removeMember(Long teamMemberId) {
        teamRepository.deleteById(teamMemberId);
    }

    @Transactional(readOnly = true)
    public List<ProjectTeam> findByProject(Long projectId) {
        return teamRepository.findByProjectId(projectId);
    }
}
