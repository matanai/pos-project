package com.example.pos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body for adding a product to the cart
 */
public record CartItemRequest(
        @NotBlank String productId,
        @Min(1) int quantity
) {}
