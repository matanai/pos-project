package com.example.pos.service;

import com.example.pos.constant.Method;
import com.example.pos.gateway.PaymentGateway;
import com.example.pos.model.Payment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentRegistryTest {

    static class CashStub implements PaymentGateway {
        @Override
        public PaymentReceipt pay(Payment payment, BigDecimal amount) {
            return new PaymentReceipt(true, "", null, null, null, null);
        }

        @Override
        public MethodInfo getInfo() {
            return new MethodInfo("CASH", "Cash");
        }
    }

    static class UnsupportedStub implements PaymentGateway {
        @Override
        public PaymentReceipt pay(Payment payment, BigDecimal amount) {
            return null;
        }

        @Override
        public MethodInfo getInfo() {
            return new MethodInfo("WALLET", "Wallet");
        }
    }

    @Test
    @DisplayName("constructor: registers supported gateways")
    void buildsRegistryForSupported() {
        var reg = new PaymentRegistry(List.of(new CashStub()));

        assertThat(reg.getGateway(Method.CASH)).isNotNull();
        assertThat(reg.getAllGateways()).containsKey(Method.CASH);
    }

    @Test
    @DisplayName("constructor: fails on unsupported gateway code")
    void throwsIfGatewayAdvertisesUnsupportedCode() {
        assertThatThrownBy(() -> new PaymentRegistry(List.of(new UnsupportedStub())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("unsupported payment method code");
    }
}