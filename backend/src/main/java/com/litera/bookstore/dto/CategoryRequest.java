package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Дані для створення/оновлення категорії")
public record CategoryRequest(
        @Schema(example = "Поезія")
        @NotBlank(message = "Назва категорії є обов'язковою")
        @Size(min = 2, max = 100, message = "Назва категорії має містити від 2 до 100 символів")
        String name,

        @Schema(example = "Збірки віршів українських і зарубіжних авторів")
        @Size(max = 500, message = "Опис не може перевищувати 500 символів")
        String description
) {
}
