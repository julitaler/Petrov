package org.example.model;

public enum ProjectStatus {
    CREATED("Создан"),
    DESIGNING("Проектирование"),
    COMPLETED("Завершён");

    private final String displayName;

    ProjectStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
