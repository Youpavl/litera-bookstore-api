package com.litera.bookstore.exception;

/** 409 — на складі менше примірників, ніж замовлено. */
public class InsufficientStockException extends BusinessRuleException {

    public InsufficientStockException(String title, int available, int requested) {
        super("Недостатньо книг «%s» на складі: доступно %d, замовлено %d".formatted(title, available, requested));
    }
}
