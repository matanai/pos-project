package com.example.pos.controller;

import com.example.pos.service.PaymentRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.example.pos.constant.Constant.Headers;

/**
 * Reports payment methods and quick health status
 *
 * @see com.example.pos.constant.Method
 */
@RestController
@RequestMapping("/api/payments")
@CrossOrigin("${app.cors.origins:http://localhost:5173}")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentRegistry paymentRegistry;

    /**
     * Lists methods with display name and current availability
     */
    @GetMapping("/methods")
    public List<MethodStatus> methods(@RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId) {
        logger.debug("Fetching payment methods (terminalId={})", terminalId);

        return paymentRegistry.getAllGateways().entrySet().stream()
                .map(e -> new MethodStatus(
                        e.getKey().name(),
                        e.getValue().getInfo().displayName(),
                        e.getValue().isAvailable(terminalId)))
                .sorted((a, b) -> {
                    if ("CASH".equals(a.code())) return -1;
                    if ("CASH".equals(b.code())) return 1;
                    return a.code().compareTo(b.code());
                })
                .toList();
    }

    /**
     * Returns a map of method code to availability
     */
    @GetMapping("/health")
    public Map<String, Boolean> health(@RequestHeader(value = Headers.X_TERMINAL_ID, required = false) String terminalId) {
        var map = methods(terminalId).stream()
                .collect(Collectors.toMap(
                        MethodStatus::code,
                        MethodStatus::available,
                        (a, b) -> a,
                        LinkedHashMap::new)
                );

        logger.debug("Health map (terminalId={}): {}", terminalId, map);
        return map;
    }

    public record MethodStatus(
            String code,
            String displayName,
            boolean available
    ) {}
}
