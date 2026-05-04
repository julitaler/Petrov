package org.example.model;

public enum TeamRole {
    LEAD("Ведущий конструктор"),
    STRUCTURAL("Конструктор несущих конструкций"),
    ARCHITECTURAL("Архитектор"),
    ELECTRICAL("Инженер-электрик"),
    PLUMBING("Инженер-сантехник"),
    VENTILATION("Инженер вентиляции");

    private final String displayName;

    TeamRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
