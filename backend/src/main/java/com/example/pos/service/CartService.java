package com.example.pos.service;

import com.example.pos.model.Cart;
import com.example.pos.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing carts per terminal
 */
@Service
public class CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartService.class);

    private final ProductRepository productRepository;

    private final Map<String, Cart> cartMap = new ConcurrentHashMap<>();

    public CartService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Returns the cart for a terminal (creates if absent)
     */
    public Cart get(String terminalId) {
        return findOrCreateCart(terminalId);
    }

    /**
     * Adds a product to a terminal's cart
     */
    public Cart add(
            String terminalId,
            String productId,
            int qty
    ) {
        var product = productRepository.findById(productId).orElseThrow(
                () -> new NoSuchElementException("Product not found: " + productId));
        var cart = findOrCreateCart(terminalId);
        cart.addItem(product, qty);

        logger.debug("Cart add terminalId={} productId={} qty={} total={}", terminalId, productId, qty, cart.getTotal());
        return cart;
    }

    /**
     * Sets item quantity for a terminal's cart
     */
    public Cart setQty(String terminalId, String productId, int qty) {
        var cart = findOrCreateCart(terminalId);
        cart.setQty(productId, qty);
        logger.debug("Cart setQty terminalId={} productId={} qty={} total={}", terminalId, productId, qty, cart.getTotal());

        return cart;
    }

    /**
     * Removes a product line from a terminal's cart
     */
    public void remove(String terminalId, String productId) {
        findOrCreateCart(terminalId).remove(productId);
        logger.debug("Cart remove terminalId={} productId={}", terminalId, productId);
    }

    /**
     * Clears a terminal's cart
     */
    public void clear(String terminalId) {
        findOrCreateCart(terminalId).clear();
        logger.info("Cart clear terminalId={}", terminalId);
    }

    /**
     * Finds or creates a cart for the given terminal
     */
    private Cart findOrCreateCart(String terminalId) {
        var key = Objects.requireNonNullElse(terminalId, "DEFAULT");
        return cartMap.computeIfAbsent(key, e -> new Cart());
    }
}
