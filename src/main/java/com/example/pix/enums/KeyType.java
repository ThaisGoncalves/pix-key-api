package com.example.pix.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum KeyType {
    CELULAR,
    EMAIL,
    CPF,
    CNPJ,
    ALEATORIA;

    @JsonCreator
    public static KeyType from(String value) {
        return switch (value.toLowerCase()) {
            case "celular" -> CELULAR;
            case "email" -> EMAIL;
            case "cpf" -> CPF;
            case "cnpj" -> CNPJ;
            case "aleatoria" -> ALEATORIA;
            default -> throw new IllegalArgumentException("Tipo de chave inválido: " + value);
        };
    }
}