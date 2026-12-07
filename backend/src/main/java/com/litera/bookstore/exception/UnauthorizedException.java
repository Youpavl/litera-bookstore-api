package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 401 — невірний email або пароль. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
