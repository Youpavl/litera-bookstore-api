package com.litera.bookstore.entity;

/**
 * Життєвий цикл замовлення (скінченний автомат):
 * NEW -> CONFIRMED -> SHIPPED -> DELIVERED,
 * NEW / CONFIRMED -> CANCELLED.
 */
public enum OrderStatus {
    NEW,
    CONFIRMED,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    /** Чи дозволений перехід з поточного статусу в {@code next}. */
    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case NEW -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == SHIPPED || next == CANCELLED;
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}
