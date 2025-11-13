package com.yanzakharevsky.courseproject.web.models.enums;

public enum EngineType {
    PETROL("Бензин"),
    DIESEL("Дизель"),
    HYBRID("Гибрид"),
    ELECTRIC("Электро");

    private final String displayName;

    EngineType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
