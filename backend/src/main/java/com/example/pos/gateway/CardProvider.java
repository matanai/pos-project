package com.example.pos.gateway;

import com.example.pos.constant.Constant;
import com.example.pos.model.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Mock card provider that always approves
 */
@Component("CARD")
public class CardProvider implements PaymentGateway {

    @Override
    public PaymentReceipt pay(Payment payment, BigDecimal amount) {
        return new PaymentReceipt(true, "Approved", "AUTH123", "RCPT123", "VISA", "1234");
    }

    @Override
    public boolean supports(String method) {
        return "CARD".equalsIgnoreCase(method);
    }

    @Override
    public MethodInfo getInfo() {
        return new MethodInfo("CARD", "Card");
    }

    @Override
    public boolean isAvailable(String terminalId) {
        return !"true".equalsIgnoreCase(System.getenv(Constant.Env.CARD_DOWN));
    }
}
