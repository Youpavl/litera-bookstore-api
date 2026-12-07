package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 409 — порушення унікальності (назва книги, email, назва категорії). */
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
