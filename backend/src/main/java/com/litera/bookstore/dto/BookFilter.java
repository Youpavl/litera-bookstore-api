package com.litera.bookstore.dto;

import java.math.BigDecimal;

/**
 * Параметри фільтрації каталогу. Будь-який параметр може бути null — тоді він не застосовується.
 */
public record BookFilter(
        String search,
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean inStock,
        Boolean onSale
) {
}
