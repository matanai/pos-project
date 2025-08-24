package com.example.pos.gateway;

import com.example.pos.model.Payment;

import java.math.BigDecimal;

/**
 * Abstraction for payment providers
 */
public interface PaymentGateway {

    /**
     * Executes a payment for the given amount
     */
    PaymentReceipt pay(Payment payment, BigDecimal amount);

    /**
     * Indicates if this gateway supports the given method code
     */
    default boolean supports(String method) {
        return false;
    }

    /**
     * Describes the gateway for UI and routing
     */
    default MethodInfo getInfo() {
        return new MethodInfo("UNKNOWN", "Unknown");
    }

    /**
     * Probes availability optionally by terminal
     */
    default boolean isAvailable(String terminalId) {
        return true;
    }

    /**
     * Display code and label for a gateway
     */
    record MethodInfo(
            String code,
            String displayName
    ) {}

    /**
     * Minimal receipt returned by gateways
     */
    record PaymentReceipt(
            boolean success,
            String message,
            String authCode,     // issuer/terminal approval code
            String providerRef,  // gateway/terminal reference
            String scheme,       // VISA/MC/etc (optional)
            String maskedPanTail // e.g. "1234" (optional)
    ) {}
}
