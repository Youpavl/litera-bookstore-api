package com.litera.bookstore.dto;

import com.litera.bookstore.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        String customerEmail,
        OrderStatus status,
        List<OrderItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal totalPrice,
        String shippingAddress,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
