package com.example.pos.gateway;

import com.example.pos.model.Payment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CashProviderTest {

    CashProvider cashProvider = new CashProvider();

    @Test
    @DisplayName("pay(): underpaid -> failure")
    void payUnderpaidReturnsFailure() {
        var payment = new Payment("CASH", new BigDecimal("4.99"), null);
        var receipt = cashProvider.pay(payment, new BigDecimal("5.00"));
        assertThat(receipt.success()).isFalse();
        assertThat(receipt.message()).contains("underpaid");
    }

    @Test
    @DisplayName("pay(): exact/over -> success")
    void payExactOrOverReturnsSuccess() {
        var exactPayment = new Payment("CASH", new BigDecimal("5.00"), null);
        var exactReceipt = cashProvider.pay(exactPayment, new BigDecimal("5.00"));
        assertThat(exactReceipt.success()).isTrue();

        var overPayment = new Payment("CASH", new BigDecimal("10.00"), null);
        var overReceipt = cashProvider.pay(overPayment, new BigDecimal("5.00"));
        assertThat(overReceipt.success()).isTrue();
    }
}
