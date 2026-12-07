package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Оформлення замовлення")
public record OrderRequest(
        @NotEmpty(message = "Замовлення має містити хоча б одну книгу")
        @Size(max = 20, message = "В одному замовленні не більше 20 позицій")
        List<@Valid OrderItemRequest> items,

        @Schema(example = "м. Тернопіль, вул. Руська, 1, кв. 5")
        @NotBlank(message = "Адреса доставки є обов'язковою")
        @Size(min = 5, max = 300, message = "Адреса має містити від 5 до 300 символів")
        String shippingAddress,

        @Schema(example = "+380671234567")
        @NotBlank(message = "Телефон є обов'язковим")
        @Pattern(regexp = "^\\+?\\d{10,13}$", message = "Телефон у форматі +380XXXXXXXXX")
        String phone
) {
}
