package com.example.pos.service;

import com.example.pos.constant.Method;
import com.example.pos.gateway.PaymentGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Registry mapping payment methods to gateway beans
 */
@Service
public class PaymentRegistry {

    private static final Logger logger = LoggerFactory.getLogger(PaymentRegistry.class);

    private final EnumMap<Method, PaymentGateway> methodToGatewayMap = new EnumMap<>(Method.class);

    /**
     * Builds the registry from discovered gateways
     */
    public PaymentRegistry(List<PaymentGateway> gateways) {
        for (PaymentGateway gateway : gateways) {
            var code = Objects.requireNonNull(gateway.getInfo().code(), "gateway code");

            try {
                var method = Method.valueOf(code.toUpperCase(Locale.ROOT));
                methodToGatewayMap.put(method, gateway);
                logger.debug("Registered payment gateway code={} bean={}", method.name(), gateway.getClass().getSimpleName());

            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException("Gateway advertises unsupported payment method code: " + code, ex);
            }
        }
    }

    public PaymentGateway getGateway(Method method) {
        return methodToGatewayMap.get(method);
    }

    public Map<Method, PaymentGateway> getAllGateways() {
        return Map.copyOf(methodToGatewayMap);
    }
}
