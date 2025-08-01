package com.example.pix.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum PersonType {
    FISICA, JURIDICA;

    @JsonCreator
    public static PersonType fromString(String value) {
        return switch (value.toLowerCase()) {
            case "fisica" -> FISICA;
            case "juridica" -> JURIDICA;
            default -> throw new IllegalArgumentException("Tipo de conta inválido: " + value);
        };
    }
}