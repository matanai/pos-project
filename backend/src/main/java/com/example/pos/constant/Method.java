package com.example.pos.constant;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;

/**
 * Supported payment methods with JSON coercion
 */
@Getter
public enum Method {
    CASH("cash"),
    CARD("card"),
    MOBILE("mobile");

    private final String code;

    Method(String code) {
        this.code = code;
    }

    /**
     * Parses a method from case-insensitive JSON value
     */
    @JsonCreator
    public static Method fromJson(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        try {
            return Method.valueOf(code.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unsupported payment method: " + code);
        }
    }
}
