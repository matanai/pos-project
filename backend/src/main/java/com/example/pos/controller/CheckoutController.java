package com.example.pos.controller;

import com.example.pos.dto.CheckoutRequest;
import com.example.pos.exception.PaymentFailedException;
import com.example.pos.model.Order;
import com.example.pos.model.Payment;
import com.example.pos.service.CartService;
import com.example.pos.service.PaymentRegistry;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.example.pos.constant.Constant.Headers;

/**
 * Handles checkout operations including idempotency and payment validation
 */
@RestController
@RequestMapping("/api/checkout")
@CrossOrigin("${app.cors.origins:http://localhost:5173}")
@RequiredArgsConstructor
public class CheckoutController {

    private static final Logger logger = LoggerFactory.getLogger(CheckoutController.class);

    private final CartService cartService;
    private final PaymentRegistry paymentRegistry;

    // TODO: should change to Redis with ttl (24h) for real POS
    private final Map<String, Order> idem = new ConcurrentHashMap<>();

    /**
     * Checks out the current cart and returns the created order
     */
    @PostMapping
    public Order checkout(
            @Valid @RequestBody CheckoutRequest body,
            @RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId,
            @RequestHeader(value = Headers.X_IDEMPOTENCY_KEY, required = false) String idemKey
    ) {
        if (idemKey != null) {
            var existing = idem.get(idemKey);
            if (existing != null) {
                logger.info("Idempotent replay terminalId={} key={}", terminalId, idemKey);
                return existing;
            }
        }

        var paymentDto = body.payment();
        var method = paymentDto.method();

        var payment = new Payment(method.name(), paymentDto.amountPaid(), paymentDto.externalRef());
        var cart = cartService.get(terminalId);
        var amount = cart.getTotal();

        var gateway = paymentRegistry.getGateway(method);
        if (gateway == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported payment method: " + method.name());
        }

        // JIT availability check
        logger.info("JIT health check method={} terminalId={}", method.name(), terminalId);

        if (!gateway.isAvailable(terminalId)) {
            logger.warn("Method unavailable at checkout: method={} terminalId={}", method.name(), terminalId);
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment method " + method.name() + " is currently unavailable"
            );
        }

        var receipt = gateway.pay(payment, amount);
        logger.info("Payment result method={} success={}", method.name(), receipt.success());

        if (!receipt.success()) {
            throw new PaymentFailedException("Payment failed: " + receipt.message());
        }

        payment.setExternalRef(receipt.providerRef());
        payment.setAuthCode(receipt.authCode());
        payment.setScheme(receipt.scheme());
        payment.setMaskedPanTail(receipt.maskedPanTail());

        var order = new Order(
                UUID.randomUUID().toString(),
                new ArrayList<>(cart.getItems()),
                amount,
                payment,
                Instant.now()
        );

        logger.debug("Order created id={} total={} method={} items={}",
                order.id(), amount, method.name(), order.items().size());

        cartService.clear(terminalId);

        if (idemKey != null) {
            idem.putIfAbsent(idemKey, order);
        }

        return order;
    }
}


