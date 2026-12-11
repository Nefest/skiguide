package com.skiguide.entity.enums;

public enum Difficulty {

    GREEN("Зелёная"),
    BLUE("Синяя"),
    RED("Красная"),
    BLACK("Чёрная");

    private final String label;

    Difficulty(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}