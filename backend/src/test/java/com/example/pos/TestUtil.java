package com.example.pos;

import com.example.pos.model.Product;

import java.math.BigDecimal;

public class TestUtil {

    private TestUtil() {}

    public static Product buildProduct(String id, String name, String price) {
        return new Product(id, name, "BAR"+ id, new BigDecimal(price), null);
    }
}
