package com.litera.bookstore.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class OrderPricingPolicyTest {

    private final OrderPricingPolicy policy = new OrderPricingPolicy(new BigDecimal("1000"), 5);

    @Test
    void noDiscountBelowThreshold() {
        OrderPricingPolicy.OrderTotals totals = policy.calculate(new BigDecimal("999.99"));

        assertThat(totals.discount()).isEqualByComparingTo("0");
        assertThat(totals.total()).isEqualByComparingTo("999.99");
    }

    @Test
    void discountFromThreshold() {
        OrderPricingPolicy.OrderTotals totals = policy.calculate(new BigDecimal("1000.00"));

        assertThat(totals.discount()).isEqualByComparingTo("50.00");
        assertThat(totals.total()).isEqualByComparingTo("950.00");
    }
}
