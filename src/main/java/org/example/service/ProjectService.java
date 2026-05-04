package org.example.service;

import org.example.dto.ProjectCreateDto;
import org.example.model.*;
import org.example.repository.ProjectRepository;
import org.example.repository.TechnicalAssignmentRepository;
import org.example.service.state.ProjectStateMachine;
import org.example.service.state.TzStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Сервис управления проектами.
 * Создаёт {@link Project} через {@link Project#builder()} (шаблон Builder),
 * проверяет переходы статуса проекта через {@link ProjectStateMachine}
 * и связанного ТЗ через {@link TzStateMachine}.
 */
@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TechnicalAssignmentRepository tzRepository;
    private final ProjectStateMachine projectStateMachine;
    private final TzStateMachine tzStateMachine;

    public ProjectService(ProjectRepository projectRepository,
                          TechnicalAssignmentRepository tzRepository,
                          ProjectStateMachine projectStateMachine,
                          TzStateMachine tzStateMachine) {
        this.projectRepository = projectRepository;
        this.tzRepository = tzRepository;
        this.projectStateMachine = projectStateMachine;
        this.tzStateMachine = tzStateMachine;
    }

    /**
     * Создаёт проект на основе зарегистрированного ТЗ.
     * Меняет статус ТЗ на {@link TzStatus#IN_PROGRESS}.
     */
    public Project createProject(ProjectCreateDto dto, User leadConstructor) {
        TechnicalAssignment tz = tzRepository.findById(dto.getTzId()).orElseThrow();

        if (projectRepository.findByTechnicalAssignmentId(tz.getId()).isPresent()) {
            throw new IllegalArgumentException("Проект для этого ТЗ уже существует");
        }

        Project project = Project.builder()
                .technicalAssignment(tz)
                .leadConstructor(leadConstructor)
                .designCost(dto.getDesignCost())
                .constructionCost(dto.getConstructionCost())
                .build();

        Project saved = projectRepository.save(project);

        tzStateMachine.validate(tz.getStatus(), TzStatus.IN_PROGRESS);
        tz.setStatus(TzStatus.IN_PROGRESS);
        tzRepository.save(tz);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<Project> findByConstructor(Long constructorId) {
        return projectRepository.findByLeadConstructorIdOrderByCreatedDateDesc(constructorId);
    }

    @Transactional(readOnly = true)
    public Optional<Project> findByTzId(Long tzId) {
        return projectRepository.findByTechnicalAssignmentId(tzId);
    }

    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectRepository.findAllByOrderByCreatedDateDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Project> findById(Long id) {
        return projectRepository.findById(id);
    }

    /** Завершение проекта. DESIGNING -> COMPLETED, ТЗ переводится в COMPLETED. */
    public void completeProject(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        projectStateMachine.validate(project.getStatus(), ProjectStatus.COMPLETED);
        project.setStatus(ProjectStatus.COMPLETED);
        projectRepository.save(project);

        TechnicalAssignment tz = project.getTechnicalAssignment();
        tzStateMachine.validate(tz.getStatus(), TzStatus.COMPLETED);
        tz.setStatus(TzStatus.COMPLETED);
        tzRepository.save(tz);
    }

    /** Старт проектирования. CREATED -> DESIGNING. */
    public void startDesigning(Long projectId) {
        Project project = projectRepository.findById(projectId).orElseThrow();
        projectStateMachine.validate(project.getStatus(), ProjectStatus.DESIGNING);
        project.setStatus(ProjectStatus.DESIGNING);
        projectRepository.save(project);
    }
}
