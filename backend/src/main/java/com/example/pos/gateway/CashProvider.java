package com.example.pos.gateway;

import com.example.pos.constant.Constant;
import com.example.pos.model.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Mock cash provider that validates cash received
 */
@Component("CASH")
public class CashProvider implements PaymentGateway {

    @Override
    public PaymentReceipt pay(Payment payment, BigDecimal amount) {
        if (payment.getAmountPaid().compareTo(amount) < 0) {
            return new PaymentReceipt(false, "Cash underpaid", null, null, null, null);
        }
        return new PaymentReceipt(true, "Cash received", "CASH-OK", "CASH-RECEIPT", null, null);
    }

    @Override
    public boolean supports(String method) {
        return "CASH".equalsIgnoreCase(method);
    }

    @Override
    public MethodInfo getInfo() {
        return new MethodInfo("CASH", "Cash");
    }

    @Override
    public boolean isAvailable(String terminalId) {
        return !"true".equalsIgnoreCase(System.getenv(Constant.Env.CASH_DOWN));
    }
}
