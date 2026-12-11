package com.skiguide.entity.enums;

public enum ObjectStatus {

    OPEN("Открыт"),
    CLOSED("Закрыт"),
    MAINTENANCE("Обслуживание");

    private final String label;

    ObjectStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}