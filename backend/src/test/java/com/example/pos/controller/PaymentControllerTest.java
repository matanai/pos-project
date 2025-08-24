package com.example.pos.controller;

import com.example.pos.constant.Method;
import com.example.pos.gateway.PaymentGateway;
import com.example.pos.service.PaymentRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    @Test
    @DisplayName("GET /payments/methods: CASH first; alphabetical after")
    void methodsAreSortedCashFirstThenAlphabetical() {
        var reg = mock(PaymentRegistry.class);
        var cash = mock(PaymentGateway.class);
        var card = mock(PaymentGateway.class);
        var mobile = mock(PaymentGateway.class);

        when(cash.getInfo()).thenReturn(new PaymentGateway.MethodInfo("CASH","Cash"));
        when(card.getInfo()).thenReturn(new PaymentGateway.MethodInfo("CARD","Card"));
        when(mobile.getInfo()).thenReturn(new PaymentGateway.MethodInfo("MOBILE","Mobile"));

        when(cash.isAvailable(null)).thenReturn(true);
        when(card.isAvailable(null)).thenReturn(false);
        when(mobile.isAvailable(null)).thenReturn(true);

        var map = new EnumMap<Method, PaymentGateway>(Method.class);
        map.put(Method.CASH, cash);
        map.put(Method.MOBILE, mobile);
        map.put(Method.CARD, card);

        when(reg.getAllGateways()).thenReturn(Map.copyOf(map));

        var paymentController = new PaymentController(reg);

        var list = paymentController.methods(null);
        assertThat(list).extracting(PaymentController.MethodStatus::code)
                .containsExactly("CASH", "CARD", "MOBILE"); // CASH first, then alpha

        var health = paymentController.health(null);
        assertThat(health.keySet()).containsExactly("CASH","CARD","MOBILE");
        assertThat(health.get("CARD")).isFalse();
        assertThat(health.get("MOBILE")).isTrue();
    }
}
