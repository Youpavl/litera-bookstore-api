package com.litera.bookstore.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BookTest {

    @Test
    void finalPriceAppliesDiscountAndRoundsToKopecks() {
        Book book = new Book();
        book.setPrice(new BigDecimal("333.33"));
        book.setDiscount(15);

        assertThat(book.getFinalPrice()).isEqualByComparingTo("283.33");
    }

    @Test
    void finalPriceWithoutDiscountEqualsPrice() {
        Book book = new Book();
        book.setPrice(new BigDecimal("520.00"));
        book.setDiscount(0);

        assertThat(book.getFinalPrice()).isEqualByComparingTo("520.00");
    }

    @Test
    void bookIsInStockOnlyWhenStockPositive() {
        Book book = new Book();
        book.setStock(0);
        assertThat(book.isInStock()).isFalse();
        book.setStock(1);
        assertThat(book.isInStock()).isTrue();
    }
}
