package com.example.pos.constant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class MethodTest {

    @Test
    @DisplayName("fromJson(): maps case-insensitively")
    void fromJsonMapsCaseInsensitively() {
        assertThat(Method.fromJson("card")).isEqualTo(Method.CARD);
        assertThat(Method.fromJson("CASH")).isEqualTo(Method.CASH);
    }

    @Test
    @DisplayName("fromJson(): rejects null/blank")
    void fromJsonRejectsNullOrBlank() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Method.fromJson(null))
                .withMessage("Payment method is required");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> Method.fromJson("  "))
                .withMessage("Payment method is required");
    }

    @Test
    @DisplayName("fromJson(): rejects unsupported method with clear message")
    void fromJsonRejectsUnsupportedMethod() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Method.fromJson("crypto"))
                .withMessage("Unsupported payment method: crypto");
    }
}