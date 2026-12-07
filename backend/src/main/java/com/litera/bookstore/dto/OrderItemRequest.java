package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @Schema(example = "1")
        @NotNull(message = "Вкажіть id книги")
        Long bookId,

        @Schema(example = "2")
        @NotNull(message = "Вкажіть кількість")
        @Min(value = 1, message = "Кількість має бути не меншою за 1")
        Integer quantity
) {
}
