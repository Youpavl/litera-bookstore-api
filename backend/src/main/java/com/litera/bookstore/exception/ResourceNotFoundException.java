package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 404 — запитаний ресурс не існує. */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }

    public static ResourceNotFoundException of(String resource, Long id) {
        return new ResourceNotFoundException("%s з id=%d не знайдено".formatted(resource, id));
    }
}
