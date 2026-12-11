package com.skiguide.entity.enums;

public enum Role {

    VISITOR("Посетитель"),
    EMPLOYEE("Сотрудник"),
    ADMIN("Администратор");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}