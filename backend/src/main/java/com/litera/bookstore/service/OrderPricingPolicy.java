package com.litera.bookstore.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Правило ціноутворення замовлення (виділено в окремий клас — патерн «Стратегія»:
 * правило можна замінити, не змінюючи OrderService).
 * Якщо сума товарів >= порогу — знижка N% на все замовлення.
 */
@Component
public class OrderPricingPolicy {

    private final BigDecimal threshold;
    private final int discountPercent;

    public OrderPricingPolicy(@Value("${app.order.bulk-discount-threshold}") BigDecimal threshold,
                              @Value("${app.order.bulk-discount-percent}") int discountPercent) {
        this.threshold = threshold;
        this.discountPercent = discountPercent;
    }

    public OrderTotals calculate(BigDecimal subtotal) {
        BigDecimal discount = BigDecimal.ZERO.setScale(2);
        if (subtotal.compareTo(threshold) >= 0) {
            discount = subtotal.multiply(BigDecimal.valueOf(discountPercent))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }
        BigDecimal normalizedSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        return new OrderTotals(normalizedSubtotal, discount, normalizedSubtotal.subtract(discount));
    }

    /** Результат розрахунку: сума позицій, знижка, до сплати. */
    public record OrderTotals(BigDecimal subtotal, BigDecimal discount, BigDecimal total) {
    }
}
