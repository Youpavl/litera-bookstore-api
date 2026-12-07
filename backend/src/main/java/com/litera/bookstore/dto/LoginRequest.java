package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Вхід у систему")
public record LoginRequest(
        @Schema(example = "admin@litera.ua")
        @NotBlank(message = "Email є обов'язковим")
        @Email(message = "Некоректний формат email")
        String email,

        @Schema(example = "Admin12345")
        @NotBlank(message = "Пароль є обов'язковим")
        String password
) {
}
