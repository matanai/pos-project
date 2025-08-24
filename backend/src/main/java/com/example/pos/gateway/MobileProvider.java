package com.example.pos.gateway;

import com.example.pos.constant.Constant;
import com.example.pos.model.Payment;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Mock mobile provider that always approves
 */
@Component("MOBILE")
public class MobileProvider implements PaymentGateway {

    @Override
    public PaymentReceipt pay(Payment payment, BigDecimal amount) {
        return new PaymentReceipt(true, "Mobile approved", "MOB999", "MRCPT999", null, null);
    }

    @Override
    public boolean supports(String method) {
        return "MOBILE".equalsIgnoreCase(method);
    }

    @Override
    public MethodInfo getInfo() {
        return new MethodInfo("MOBILE", "Mobile");
    }

    @Override
    public boolean isAvailable(String terminalId) {
        return !"true".equalsIgnoreCase(System.getenv(Constant.Env.MOBILE_DOWN));
    }
}
