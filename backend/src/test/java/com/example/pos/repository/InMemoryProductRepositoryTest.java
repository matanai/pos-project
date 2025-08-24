package com.example.pos.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class InMemoryProductRepositoryTest {

    @Test
    @DisplayName("findAll/findById/findByBarcode: happy paths and misses")
    void repositoryBasicsHappyPathsAndMisses() {
        var repository = new InMemoryProductRepository();
        assertThat(repository.findAll()).isNotEmpty();

        assertThat(repository.findById("P0001")).isPresent();
        assertThat(repository.findByBarcode("20250001")).isPresent();

        assertThat(repository.findById("NOPE")).isEmpty();
        assertThat(repository.findByBarcode("NOPE")).isEmpty();
    }
}
