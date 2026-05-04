package org.example.service.state;

import org.example.model.ProjectStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Реализация шаблона GoF <b>State</b> для жизненного цикла проекта.
 * Аналог {@link TzStateMachine}, но для {@link ProjectStatus}.
 */
@Component
public class ProjectStateMachine {

    private final Map<ProjectStatus, Set<ProjectStatus>> allowed = new EnumMap<>(ProjectStatus.class);

    public ProjectStateMachine() {
        allowed.put(ProjectStatus.CREATED, EnumSet.of(ProjectStatus.DESIGNING));
        allowed.put(ProjectStatus.DESIGNING, EnumSet.of(ProjectStatus.COMPLETED));
        allowed.put(ProjectStatus.COMPLETED, EnumSet.noneOf(ProjectStatus.class));
    }

    public void validate(ProjectStatus from, ProjectStatus to) {
        Set<ProjectStatus> next = allowed.getOrDefault(from, EnumSet.noneOf(ProjectStatus.class));
        if (!next.contains(to)) {
            throw new IllegalStateException(
                    "Недопустимый переход статуса проекта: " + from + " -> " + to);
        }
    }
}
