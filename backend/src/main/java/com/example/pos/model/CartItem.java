package com.example.pos.model;

import java.math.BigDecimal;

/**
 * Line item in the cart with product and quantity
 */
public record CartItem(
        Product product,
        int quantity
) {
    /**
     * Calculates line total
     */
    public BigDecimal itemTotal() {
        return product().price().multiply(BigDecimal.valueOf(quantity));
    }
}

