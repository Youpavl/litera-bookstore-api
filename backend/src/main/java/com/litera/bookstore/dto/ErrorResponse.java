package com.litera.bookstore.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Єдиний формат відповіді з помилкою.
 * fieldErrors — помилки валідації по полях (порожній, якщо їх немає).
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, path, Map.of());
    }
}
