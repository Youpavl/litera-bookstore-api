package com.litera.bookstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookResponse(
        Long id,
        String title,
        String description,
        BigDecimal price,
        Integer discount,
        BigDecimal finalPrice,
        Integer stock,
        boolean inStock,
        String imageUrl,
        Long categoryId,
        String categoryName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
