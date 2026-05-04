package org.example.model;

public enum Role {
    ADMIN("Администратор"),
    CUSTOMER("Заказчик"),
    CONSTRUCTOR("Конструктор");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
