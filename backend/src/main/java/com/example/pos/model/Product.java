package com.example.pos.model;

import java.math.BigDecimal;

/**
 * Product in the catalog with barcode and price
 */
public record Product(
        String id,
        String name,
        String barcode,
        BigDecimal price,
        String photoUrl
) {}
