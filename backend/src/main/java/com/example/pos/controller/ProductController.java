package com.example.pos.controller;

import com.example.pos.model.Product;
import com.example.pos.repository.ProductRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

/**
 * Exposes product listing, lookup by ID, and barcode scan
 */
@RestController
@RequestMapping("/api")
@CrossOrigin("${app.cors.origins:http://localhost:5173}")
@Validated
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    /**
     * Returns all products
     */
    @GetMapping("/products")
    public Collection<Product> all() {
        return productRepository.findAll();
    }

    /**
     * Returns a product by id or 404 if missing
     */
    @GetMapping("/products/{id}")
    public Product byId(@PathVariable String id) {
        return productRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id)
        );
    }

    /**
     * Resolves a barcode/PLU to a product or 404 if unknown
     */
    @GetMapping("/scan")
    public Product scan(@NotBlank @RequestParam String code) {
        return productRepository.findByBarcode(code).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Barcode not found: " + code)
        );
    }
}
