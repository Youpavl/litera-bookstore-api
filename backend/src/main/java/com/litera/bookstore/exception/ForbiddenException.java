package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 403 — користувач автентифікований, але не має права на цю дію (наприклад, чуже замовлення). */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
