package com.example.pos.dto;

import com.example.pos.constant.Method;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Checkout request with payment details
 */
public record CheckoutRequest(@NotNull @Valid PaymentDto payment) {
    public record PaymentDto(
            @NotNull Method method,
            @Positive BigDecimal amountPaid,
            String externalRef
    ) {}
}

