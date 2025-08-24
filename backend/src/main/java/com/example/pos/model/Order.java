package com.example.pos.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Immutable order snapshot returned after checkout
 */
public record Order(
        String id,
        List<CartItem> items,
        BigDecimal total,
        Payment payment,
        Instant createdAt
) {}
