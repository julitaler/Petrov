package org.example.model;

public enum BuildingType {
    RESIDENTIAL("Жилое"),
    COMMERCIAL("Коммерческое"),
    INDUSTRIAL("Промышленное"),
    PUBLIC("Общественное");

    private final String displayName;

    BuildingType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
