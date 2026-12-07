package com.litera.bookstore.specification;

import com.litera.bookstore.dto.BookFilter;
import com.litera.bookstore.entity.Book;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * Патерн «Специфікація»: кожна умова фільтра — окремий метод, умови комбінуються через and().
 * Так можна фільтрувати за будь-якою комбінацією параметрів без окремого методу в репозиторії.
 */
public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> fromFilter(BookFilter filter) {
        Specification<Book> spec = (root, query, cb) -> cb.conjunction();
        if (filter == null) {
            return spec;
        }
        if (filter.search() != null && !filter.search().isBlank()) {
            spec = spec.and(textContains(filter.search()));
        }
        if (filter.categoryId() != null) {
            spec = spec.and(hasCategory(filter.categoryId()));
        }
        if (filter.minPrice() != null) {
            spec = spec.and(priceFrom(filter.minPrice()));
        }
        if (filter.maxPrice() != null) {
            spec = spec.and(priceTo(filter.maxPrice()));
        }
        if (Boolean.TRUE.equals(filter.inStock())) {
            spec = spec.and(inStock());
        }
        if (Boolean.TRUE.equals(filter.onSale())) {
            spec = spec.and(onSale());
        }
        return spec;
    }

    /** Пошук підрядка в назві або описі без урахування регістру. */
    public static Specification<Book> textContains(String text) {
        String pattern = "%" + text.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.<String>get("title")), pattern),
                cb.like(cb.lower(root.<String>get("description")), pattern));
    }

    public static Specification<Book> hasCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Book> priceFrom(BigDecimal min) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), min);
    }

    public static Specification<Book> priceTo(BigDecimal max) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), max);
    }

    public static Specification<Book> inStock() {
        return (root, query, cb) -> cb.greaterThan(root.<Integer>get("stock"), 0);
    }

    public static Specification<Book> onSale() {
        return (root, query, cb) -> cb.greaterThan(root.<Integer>get("discount"), 0);
    }
}
