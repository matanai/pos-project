package com.example.pos.advice;

import com.example.pos.exception.PaymentFailedException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Translates exceptions to RFC7807 ProblemDetails
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /**
     * Maps ResponseStatusException to ProblemDetail
     */
    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail handle(ResponseStatusException ex) {
        logger.warn("ResponseStatusException status={} reason={}", ex.getStatusCode(), ex.getReason());
        return ProblemDetail.forStatusAndDetail(ex.getStatusCode(), ex.getReason());
    }

    /**
     * Returns 400 for missing required query parameters
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    ProblemDetail handleMissingParam(MissingServletRequestParameterException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setDetail("Missing required parameter: " + ex.getParameterName());
        return pd;
    }

    /**
     * Returns 400 for type mismatches in request parameters
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setDetail("Invalid value for: " + ex.getName());
        return pd;
    }

    /**
     * Returns 400 for malformed JSON payloads
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Malformed JSON");
        pd.setDetail("Request body could not be parsed");
        return pd;
    }

    /**
     * Returns 400 for constraint violations on parameters
     */
    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setDetail("Request parameter validation failed");
        pd.setProperty("errors", ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        "field", String.valueOf(v.getPropertyPath()),
                        "message", v.getMessage()
                ))
                .toList());
        return pd;
    }

    /**
     * Returns 400 for bean validation errors in bodies
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Validation failed");
        pd.setProperty("errors", ex.getBindingResult().getFieldErrors()
                .stream()
                .map(e -> Map.of(
                        "field", e.getField(),
                        "message", e.getDefaultMessage() != null ? e.getDefaultMessage() : "n/a"
                )).toList());

        return pd;
    }

    /**
     * Returns 400 for illegal argument errors
     */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        logger.warn("Bad request: {}", ex.getMessage());
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Bad request");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    /**
     * Returns 404 for missing resources
     */
    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail handleNoSuchElement(NoSuchElementException ex) {
        logger.warn("Not found: {}", ex.getMessage());
        var pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("Not found");
        pd.setDetail(ex.getMessage() != null ? ex.getMessage() : "Resource not found");
        return pd;
    }

    /**
     * Returns 400 for payment failures
     */
    @ExceptionHandler(PaymentFailedException.class)
    ProblemDetail handlePaymentFailed(PaymentFailedException ex) {
        logger.warn("Payment failed: {}", ex.getMessage());
        var pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Payment failed");
        pd.setDetail(ex.getMessage());
        return pd;
    }

    /**
     * Returns 500 for unhandled exceptions
     */
    @ExceptionHandler(Exception.class)
    ProblemDetail handleGeneric(Exception ex) {
        logger.error("Unexpected error", ex);
        var pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Unexpected error");
        pd.setDetail("Something went wrong");
        return pd;
    }
}
