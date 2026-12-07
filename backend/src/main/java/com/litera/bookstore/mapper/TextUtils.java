package com.litera.bookstore.mapper;

/** Дрібні допоміжні методи для роботи з рядками в мапперах. */
final class TextUtils {

    private TextUtils() {
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
