package com.litera.bookstore.dto;

import com.litera.bookstore.entity.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(
        @Schema(example = "CONFIRMED")
        @NotNull(message = "Вкажіть новий статус")
        OrderStatus status
) {
}
