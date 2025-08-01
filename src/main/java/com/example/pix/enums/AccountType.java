package com.example.pix.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum AccountType {
    CORRENTE,
    POUPANCA;

    @JsonCreator
    public static AccountType fromString(String value) {
        return switch (value.toLowerCase()) {
            case "corrente" -> CORRENTE;
            case "poupança", "poupanca" -> POUPANCA;
            default -> throw new IllegalArgumentException("Tipo de conta inválido: " + value);
        };
    }
}
