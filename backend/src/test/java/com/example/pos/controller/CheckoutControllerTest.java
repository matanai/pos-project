package com.example.pos.controller;

import com.example.pos.constant.Method;
import com.example.pos.dto.CheckoutRequest;
import com.example.pos.model.Cart;
import com.example.pos.model.Payment;
import com.example.pos.model.Product;
import com.example.pos.service.CartService;
import com.example.pos.service.PaymentRegistry;
import com.example.pos.gateway.PaymentGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CheckoutControllerTest {

    CartService cartService = mock(CartService.class);
    PaymentRegistry paymentRegistry = mock(PaymentRegistry.class);
    PaymentGateway paymentGateway = mock(PaymentGateway.class);

    CheckoutController checkoutController = new CheckoutController(cartService, paymentRegistry);

    @Test
    @DisplayName("POST /checkout: idempotency replays same order; clears only once")
    void checkoutIdempotencyReplaysSameOrderAndClearsOnce() {
        var cart = new Cart();
        cart.addItem(new Product("P1","Coffee","B1", new BigDecimal("1.50"), null), 2);

        when(cartService.get(any())).thenReturn(cart);
        when(paymentRegistry.getGateway(Method.CASH)).thenReturn(paymentGateway);
        when(paymentGateway.isAvailable(any())).thenReturn(true);
        when(paymentGateway.pay(any(Payment.class), eq(cart.getTotal())))
                .thenReturn(new PaymentGateway.PaymentReceipt(true, "ok", "AUTH","REF", null, null));

        var req = new CheckoutRequest(new CheckoutRequest.PaymentDto(Method.CASH, cart.getTotal(), null));

        var order1 = checkoutController.checkout(req, "T", "KEY-1");
        var order2 = checkoutController.checkout(req, "T", "KEY-1");

        assertThat(order2.id()).isEqualTo(order1.id());

        verify(cartService, times(1)).clear("T");
        verify(paymentGateway, times(1)).pay(any(), any());
    }
}
