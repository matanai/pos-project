package com.example.pos.integration;

import com.example.pos.constant.Constant;
import com.example.pos.gateway.CardProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static com.example.pos.constant.Constant.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutControllerIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private static final String T = "T-IDEM";

    @MockitoBean(answers = Answers.CALLS_REAL_METHODS)
    CardProvider cardProvider;

    private String addItem(String terminalId, String productId, int qty) throws Exception {
        return mockMvc.perform(post("/api/cart/items")
                        .header(Headers.X_TERMINAL_ID, terminalId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(Map.of("productId", productId, "quantity", qty))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    @DisplayName("POST /checkout (CASH): idempotent with same X-Idempotency-Key; clears cart")
    void checkoutCashIsIdempotentAndClearsCart() throws Exception {
        addItem(T, "P0001", 2);

        var cartJson = mockMvc.perform(get("/api/cart").header(Headers.X_TERMINAL_ID, T))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        var total = new BigDecimal(objectMapper.readTree(cartJson).get("total").asText());

        var body = Map.of("payment", Map.of("method","CASH","amountPaid", total));

        var resp1 = mockMvc.perform(post("/api/checkout")
                        .header(Headers.X_TERMINAL_ID, T)
                        .header(Headers.X_IDEMPOTENCY_KEY, "KEY-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String orderId1 = objectMapper.readTree(resp1).get("id").asText();

        mockMvc.perform(get("/api/cart").header(Headers.X_TERMINAL_ID, T))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        var resp2 = mockMvc.perform(post("/api/checkout")
                        .header(Headers.X_TERMINAL_ID, T)
                        .header(Headers.X_IDEMPOTENCY_KEY, "KEY-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String orderId2 = objectMapper.readTree(resp2).get("id").asText();

        assertThat(orderId2).isEqualTo(orderId1);
    }

    @Test
    @DisplayName("POST /checkout (CASH): underpaid -> 400 'Payment failed'")
    void checkoutCashUnderpaidReturns400() throws Exception {
        addItem(T, "P0001", 1);

        var cartJson = mockMvc.perform(get("/api/cart").header(Headers.X_TERMINAL_ID, T))
                .andReturn().getResponse().getContentAsString();
        var total = new BigDecimal(objectMapper.readTree(cartJson).get("total").asText());
        var body = Map.of("payment", Map.of("method","CASH","amountPaid", total.subtract(new BigDecimal("0.01"))));

        mockMvc.perform(post("/api/checkout")
                        .header(Headers.X_TERMINAL_ID, T)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Payment failed"));
    }

    @Test
    @DisplayName("POST /checkout (CARD): method unavailable -> 503 'Service Unavailable'")
    void checkoutCardUnavailableReturns503() throws Exception {
        when(cardProvider.getInfo()).thenReturn(new com.example.pos.gateway.PaymentGateway.MethodInfo("CARD","Card"));
        when(cardProvider.isAvailable(any())).thenReturn(false);

        addItem(T, "P0002", 1);

        var cartJson = mockMvc.perform(get("/api/cart").header(Headers.X_TERMINAL_ID, T))
                .andReturn().getResponse().getContentAsString();
        var total = new BigDecimal(objectMapper.readTree(cartJson).get("total").asText());
        var body = Map.of("payment", Map.of("method","CARD","amountPaid", total));

        mockMvc.perform(post("/api/checkout")
                        .header(Headers.X_TERMINAL_ID, T)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(body)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value("Service Unavailable"));
    }
}