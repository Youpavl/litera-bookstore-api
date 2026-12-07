package com.litera.bookstore.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Зручна відповідь із пагінацією. Сторінки нумеруються з 1.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last,
        List<String> sort
) {

    public static <T> PageResponse<T> from(Page<T> page) {
        List<String> sort = page.getSort().stream()
                .map(order -> order.getProperty() + ":" + order.getDirection().name().toLowerCase())
                .toList();
        return new PageResponse<>(
                page.getContent(),
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast(),
                sort);
    }
}
