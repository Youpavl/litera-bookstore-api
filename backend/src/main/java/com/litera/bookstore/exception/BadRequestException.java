package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 400 — некоректні параметри запиту, які не перевіряються анотаціями. */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
