package com.litera.bookstore.util;

import com.litera.bookstore.exception.BadRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Створює Pageable з параметрів запиту.
 * Формат сортування: {@code sort=price:desc,title:asc} або {@code sort=price:desc&sort=title}
 * (напрям за замовчуванням — asc). Дозволені лише поля з білого списку.
 */
public final class PageRequestFactory {

    public static final int MAX_PAGE_SIZE = 100;

    private PageRequestFactory() {
    }

    /**
     * @param page          номер сторінки, починаючи з 1
     * @param size          розмір сторінки (1..100)
     * @param sortParams    список "поле:напрям"
     * @param allowedFields поля, за якими дозволено сортувати
     * @param defaultSort   сортування, якщо параметр не передано
     */
    public static Pageable of(int page, int size, List<String> sortParams, Set<String> allowedFields,
                              Sort defaultSort) {
        if (page < 1) {
            throw new BadRequestException("Номер сторінки має бути не меншим за 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Розмір сторінки має бути від 1 до " + MAX_PAGE_SIZE);
        }
        Sort sort = parseSort(sortParams, allowedFields, defaultSort);
        // Додаємо id як останній критерій, щоб порядок між сторінками був стабільним
        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, "id"));
        }
        return PageRequest.of(page - 1, size, sort);
    }

    public static Sort parseSort(List<String> sortParams, Set<String> allowedFields, Sort defaultSort) {
        if (sortParams == null || sortParams.isEmpty()) {
            return defaultSort;
        }
        List<Sort.Order> orders = new ArrayList<>();
        for (String param : sortParams) {
            if (param == null || param.isBlank()) {
                continue;
            }
            String[] parts = param.trim().split(":");
            String property = parts[0].trim();
            if (!allowedFields.contains(property)) {
                throw new BadRequestException("Сортування за полем '%s' не підтримується. Доступні поля: %s"
                        .formatted(property, String.join(", ", allowedFields)));
            }
            Sort.Direction direction = Sort.Direction.ASC;
            if (parts.length > 1) {
                Optional<Sort.Direction> parsed = Sort.Direction.fromOptionalString(parts[1].trim());
                direction = parsed.orElseThrow(() -> new BadRequestException(
                        "Напрям сортування для поля '%s' має бути asc або desc".formatted(property)));
            }
            orders.add(new Sort.Order(direction, property));
        }
        return orders.isEmpty() ? defaultSort : Sort.by(orders);
    }
}
