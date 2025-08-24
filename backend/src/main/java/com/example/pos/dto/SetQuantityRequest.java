package com.example.pos.dto;

import jakarta.validation.constraints.Min;

/**
 * Request body for setting quantity on a cart line
 */
public record SetQuantityRequest(@Min(0) int quantity) {}
