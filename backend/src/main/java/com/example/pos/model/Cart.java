package com.example.pos.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mutable cart implemented over a product -> item map
 *
 * @see CartItem
 * @see Product
 */
public class Cart {
    private final Map<String, CartItem> cartItemMap = new LinkedHashMap<>();

    /**
     * Returns a snapshot of current items
     */
    @JsonProperty
    public synchronized Collection<CartItem> getItems() {
        return List.copyOf(cartItemMap.values());
    }

    @JsonProperty
    public synchronized BigDecimal getTotal() {
        return cartItemMap.values().stream()
                .map(CartItem::itemTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public synchronized void addItem(Product product, int qty){
        cartItemMap.merge(
                product.id(),
                new CartItem(product, qty),
                (a,b)-> new CartItem(product, a.quantity() + b.quantity())
        );
    }

    public synchronized void setQty(String productId, int qty){
        if (qty <= 0) {
            cartItemMap.remove(productId);
            return;
        }

        cartItemMap.computeIfPresent(
                productId,
                (s, item) -> new CartItem(item.product(), qty)
        );
    }

    public synchronized void remove(String productId) {
        cartItemMap.remove(productId);
    }

    public synchronized void clear() {
        cartItemMap.clear();
    }
}
