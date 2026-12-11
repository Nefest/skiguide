package com.skiguide.entity.enums;

public enum LiftType {

    CHAIRLIFT("Кресельный"),
    GONDOLA("Гондольный"),
    SURFACE_LIFT("Бугельный"),
    MAGIC_CARPET("Ленточный");

    private final String label;

    LiftType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}