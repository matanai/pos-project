package com.example.pos.service;

import com.example.pos.model.Product;
import com.example.pos.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {

    ProductRepository repository = mock(ProductRepository.class);
    CartService cartService = new CartService(repository);

    private static Product p(String id, String barcode, String price) {
        return new Product(id, id, barcode, new BigDecimal(price), null);
    }

    @Test
    @DisplayName("add(): adds product; per-terminal isolation")
    void addAddsProductAndMaintainsPerTerminalIsolation() {
        when(repository.findById("P1")).thenReturn(Optional.of(p("P1","B1","1.50")));
        when(repository.findById("P2")).thenReturn(Optional.of(p("P2","B2","2.00")));

        var t1 = "T-1"; var t2 = "T-2";
        cartService.add(t1, "P1", 2);
        cartService.add(t2, "P2", 1);

        assertThat(cartService.get(t1).getTotal()).isEqualByComparingTo("3.00");
        assertThat(cartService.get(t2).getTotal()).isEqualByComparingTo("2.00");
    }

    @Test
    @DisplayName("add(): throws when product missing")
    void addThrowsWhenProductMissing() {
        when(repository.findById("NOPE")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cartService.add("T", "NOPE", 1))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("Product not found: NOPE");
    }

    @Test
    @DisplayName("setQty()/remove()/clear(): updates & cleanup")
    void setQtyRemoveAndClearUpdateCart() {
        when(repository.findById("P1")).thenReturn(Optional.of(p("P1","B1","1.00")));

        var terminal = "T";
        cartService.add(terminal, "P1", 3);
        assertThat(cartService.get(terminal).getTotal()).isEqualByComparingTo("3.00");

        cartService.setQty(terminal, "P1", 1);
        assertThat(cartService.get(terminal).getTotal()).isEqualByComparingTo("1.00");

        cartService.setQty(terminal, "P1", 0);
        assertThat(cartService.get(terminal).getItems()).isEmpty();

        cartService.add(terminal, "P1", 2);
        cartService.remove(terminal, "P1");
        assertThat(cartService.get(terminal).getItems()).isEmpty();

        cartService.add(terminal, "P1", 1);
        cartService.clear(terminal);
        assertThat(cartService.get(terminal).getItems()).isEmpty();
    }
}
