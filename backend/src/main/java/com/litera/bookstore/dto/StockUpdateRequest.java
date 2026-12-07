package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Зміна залишку на складі: додатне число — надходження, від'ємне — списання")
public record StockUpdateRequest(
        @Schema(example = "5")
        @NotNull(message = "Вкажіть, на скільки змінити залишок")
        Integer change
) {
}
