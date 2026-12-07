package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/**
 * Базовий виняток застосунку: кожен нащадок знає свій HTTP-статус.
 * GlobalExceptionHandler обробляє всіх нащадків одним методом (поліморфізм).
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
