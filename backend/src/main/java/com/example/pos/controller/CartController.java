package com.example.pos.controller;

import com.example.pos.dto.CartItemRequest;
import com.example.pos.dto.SetQuantityRequest;
import com.example.pos.model.Cart;
import com.example.pos.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.example.pos.constant.Constant.Headers;

/**
 * Manages per-terminal carts and line items
 */
@RestController
@RequestMapping("/api/cart")
@CrossOrigin("${app.cors.origins:http://localhost:5173}")
@Validated
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * Gets the current cart for a terminal (auto-creates)
     */
    @GetMapping
    public Cart get(@RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId) {
        return cartService.get(terminalId);
    }

    /**
     * Adds an item to the cart
     */
    @PostMapping("/items")
    public Cart add(
            @RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId,
            @Valid @RequestBody CartItemRequest body
    ) {
        return cartService.add(terminalId, body.productId(), body.quantity());
    }

    /**
     * Sets quantity for a product (0 removes the line)
     */
    @PatchMapping("/items/{id}")
    public Cart set(
            @RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId,
            @PathVariable("id") String id,
            @Valid @RequestBody SetQuantityRequest body
    ) {
        return cartService.setQty(terminalId, id, body.quantity());
    }

    /**
     * Removes a line item from the cart
     */
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> remove(
            @RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId,
            @PathVariable("id") String id
    ) {
        cartService.remove(terminalId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Clears the cart
     */
    @DeleteMapping
    public ResponseEntity<Void> clear(
            @RequestHeader(value = Headers.X_TERMINAL_ID, required = false)
            String terminalId
    ) {
        cartService.clear(terminalId);
        return ResponseEntity.noContent().build();
    }
}
