package com.example.pos.controller;

import com.example.pos.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static com.example.pos.TestUtil.buildProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductControllerTest {

    ProductRepository productRepository = mock(ProductRepository.class);
    ProductController productController = new ProductController(productRepository);

    @Test
    @DisplayName("GET /products/{id}: 200 when found")
    void getByIdReturns200WhenFound() {
        when(productRepository.findById("P1"))
                .thenReturn(Optional.of(buildProduct("P1", "Coffee", "1.00")));

        var p = productController.byId("P1");
        assertThat(p.id()).isEqualTo("P1");
    }

    @Test
    @DisplayName("GET /products/{id}: 404 when missing")
    void getByIdReturns404WhenMissing() {
        when(productRepository.findById("NOPE")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productController.byId("NOPE"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404 NOT_FOUND")
                .hasMessageContaining("Product not found: NOPE");
    }
}
