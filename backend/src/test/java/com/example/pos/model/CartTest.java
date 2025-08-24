package com.example.pos.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.example.pos.TestUtil.buildProduct;
import static org.assertj.core.api.Assertions.assertThat;

class CartTest {

    @Test
    @DisplayName("addItem(): merges quantities and rounds total (HALF_UP, 2dp)")
    void addItemMergesQuantitiesAndSumsTotals() {
        var cart = new Cart();
        var product = buildProduct("P1", "Coffee", "1.10");

        cart.addItem(product, 2); // 2.20
        cart.addItem(product, 1); // -> 3 total

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().iterator().next().quantity()).isEqualTo(3);
        assertThat(cart.getTotal()).isEqualByComparingTo("3.30"); // 1.10 * 3
    }

    @Test
    @DisplayName("setQty(): replaces line; qty <= 0 removes")
    void setQtyReplacesLineAndZeroRemoves() {
        var cart = new Cart();
        var product = new Product("P2", "Milk", "BARP2", new BigDecimal("1.00"), null);

        cart.addItem(product, 2);
        cart.setQty(product.id(), 5);
        assertThat(cart.getItems().iterator().next().quantity()).isEqualTo(5);

        cart.setQty(product.id(), 0);
        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.getTotal()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("remove()/clear(): remove one and wipe all")
    void removeAndClearEmptyCart() {
        var cart = new Cart();
        var product1 = buildProduct("A", "A", "0.50");
        var product2 = buildProduct("B", "B", "2.00");
        cart.addItem(product1, 1);
        cart.addItem(product2, 1);

        cart.remove(product1.id());
        assertThat(cart.getItems()).extracting(item -> item.product().id()).containsExactly("B");

        cart.clear();
        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.getTotal()).isEqualByComparingTo("0.00");
    }
}