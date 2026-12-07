package com.litera.bookstore.mapper;

import com.litera.bookstore.dto.OrderItemResponse;
import com.litera.bookstore.dto.OrderResponse;
import com.litera.bookstore.entity.Order;
import com.litera.bookstore.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

/** Перетворення Order -> DTO разом із позиціями. */
@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getEmail(),
                order.getStatus(),
                items,
                order.getSubtotal(),
                order.getDiscountAmount(),
                order.getTotalPrice(),
                order.getShippingAddress(),
                order.getPhone(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getBook().getId(),
                item.getBook().getTitle(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal());
    }
}
