package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Дані для створення/оновлення книги")
public record BookRequest(
        @Schema(example = "Кобзар")
        @NotBlank(message = "Назва є обов'язковою")
        @Size(min = 2, max = 200, message = "Назва має містити від 2 до 200 символів")
        String title,

        @Schema(example = "Збірка поетичних творів Тараса Шевченка.")
        @NotBlank(message = "Опис є обов'язковим")
        @Size(min = 10, max = 2000, message = "Опис має містити від 10 до 2000 символів")
        String description,

        @Schema(example = "350.00")
        @NotNull(message = "Ціна є обов'язковою")
        @DecimalMin(value = "0.01", message = "Ціна має бути більшою за 0")
        @Digits(integer = 8, fraction = 2, message = "Ціна: не більше 8 цифр до коми і 2 після")
        BigDecimal price,

        @Schema(example = "10", description = "Знижка у відсотках (0..100)")
        @NotNull(message = "Знижка є обов'язковою (0, якщо знижки немає)")
        @Min(value = 0, message = "Знижка не може бути від'ємною")
        @Max(value = 100, message = "Знижка не може перевищувати 100%")
        Integer discount,

        @Schema(example = "15")
        @NotNull(message = "Кількість на складі є обов'язковою")
        @Min(value = 0, message = "Кількість не може бути від'ємною")
        @Max(value = 100000, message = "Кількість не може перевищувати 100000")
        Integer stock,

        @Schema(example = "/images/books/kobzar.jpg")
        @Size(max = 500, message = "Посилання на зображення задовге")
        @Pattern(regexp = "^$|^(/|https?://).+", message = "Зображення: шлях має починатися з / або http(s)://")
        String imageUrl,

        @Schema(example = "1")
        @NotNull(message = "Категорія є обов'язковою")
        Long categoryId
) {
}
