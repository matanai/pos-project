package com.example.pos.repository;

import com.example.pos.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * Read-only product repository for catalog and barcode lookups
 */
public interface ProductRepository {
    List<Product> findAll();
    Optional<Product> findById(String id);
    Optional<Product> findByBarcode(String id);
}
