package com.example.pos.model;

import lombok.Data;

import java.math.BigDecimal;

/**
 * Payment details captured for an order
 */
@Data
public class Payment {
    private String method;
    private BigDecimal amountPaid;
    private String externalRef;
    private String authCode;
    private String scheme;
    private String maskedPanTail;

    public Payment(String method, BigDecimal amountPaid, String externalRef) {
        this.method = method;
        this.amountPaid = amountPaid;
        this.externalRef = externalRef;
    }
}
