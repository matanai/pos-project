package com.example.pos.gateway;

import com.example.pos.model.Payment;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CardProviderTest {

    CardProvider cardProvider = new CardProvider();

    @Test
    @DisplayName("pay(): returns approval and card meta")
    void payReturnsApprovalAndCardMetadata() {
        var payment = new Payment("CARD", new BigDecimal("12.34"), null);
        var receipt = cardProvider.pay(payment, new BigDecimal("12.34"));
        assertThat(receipt.success()).isTrue();
        assertThat(receipt.authCode()).isNotBlank();
        assertThat(receipt.providerRef()).isNotBlank();
        assertThat(receipt.scheme()).isEqualTo("VISA");
        assertThat(receipt.maskedPanTail()).isEqualTo("1234");
    }

    @Test
    @DisplayName("getInfo(): stable code/displayName")
    void getInfoReturnsStableValues() {
        var info = cardProvider.getInfo();
        assertThat(info.code()).isEqualTo("CARD");
        assertThat(info.displayName()).isEqualTo("Card");
    }
}
