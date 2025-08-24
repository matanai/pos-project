package com.example.pos.advice;

import com.example.pos.exception.PaymentFailedException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    ApiExceptionHandler exceptionHandler = new ApiExceptionHandler();

    @Test
    @DisplayName("PaymentFailedException -> 400 'Payment failed'")
    void paymentFailedIs400WithTitle() {
        ProblemDetail pd = exceptionHandler.handlePaymentFailed(new PaymentFailedException("nope"));
        assertThat(pd.getStatus()).hasToString("400");
        assertThat(pd.getTitle()).isEqualTo("Payment failed");
        assertThat(pd.getDetail()).isEqualTo("nope");
    }

    @Test
    @DisplayName("MissingServletRequestParameter -> 400 'Validation failed'")
    void missingParamHasValidationTitle() {
        var pd = exceptionHandler.handleMissingParam(new MissingServletRequestParameterException("code","string"));
        assertThat(pd.getStatus()).hasToString("400");
        assertThat(pd.getTitle()).isEqualTo("Validation failed");
        assertThat(String.valueOf(pd.getDetail())).contains("code");
    }

    @Test
    @DisplayName("MethodArgumentTypeMismatch -> 400 'Validation failed'")
    void typeMismatchHasValidationTitle() {
        var ex = new MethodArgumentTypeMismatchException("x", String.class, "code", null, new IllegalArgumentException());
        ProblemDetail pd = exceptionHandler.handleTypeMismatch(ex);
        assertThat(pd.getStatus()).hasToString("400");
        assertThat(pd.getTitle()).isEqualTo("Validation failed");
        assertThat(String.valueOf(pd.getDetail())).contains("code");
    }
}
