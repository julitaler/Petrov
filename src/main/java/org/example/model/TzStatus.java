package org.example.model;

public enum TzStatus {
    NEW("Новое"),
    REGISTERED("Зарегистрировано"),
    IN_PROGRESS("В работе"),
    COMPLETED("Завершено"),
    REJECTED("Отклонено");

    private final String displayName;

    TzStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
