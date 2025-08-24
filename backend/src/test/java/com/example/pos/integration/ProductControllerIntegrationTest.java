package com.example.pos.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/products: returns a list")
    void listProductsReturnsArray() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", not(empty())));
    }

    @Test
    @DisplayName("GET /api/products/{id}: 200 when found; 404 when missing")
    void getProductByIdHandlesFoundAndMissing() throws Exception {
        mockMvc.perform(get("/api/products/P0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("P0001"));

        mockMvc.perform(get("/api/products/P9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail", containsString("Product not found")));
    }

    @Test
    @DisplayName("GET /api/scan: 400 when 'code' missing; 200 when known")
    void scanRequiresCodeAndResolvesKnownBarcode() throws Exception {
        mockMvc.perform(get("/api/scan")) // missing param
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));

        mockMvc.perform(get("/api/scan").param("code", "20250001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("P0001"));
    }
}
