package com.litera.bookstore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Реєстрація нового покупця")
public record RegisterRequest(
        @Schema(example = "Іван Петренко")
        @NotBlank(message = "Ім'я є обов'язковим")
        @Size(min = 2, max = 100, message = "Ім'я має містити від 2 до 100 символів")
        String fullName,

        @Schema(example = "ivan@example.com")
        @NotBlank(message = "Email є обов'язковим")
        @Email(message = "Некоректний формат email")
        @Size(max = 150, message = "Email задовгий")
        String email,

        @Schema(example = "Secret123")
        @NotBlank(message = "Пароль є обов'язковим")
        @Size(min = 8, max = 72, message = "Пароль має містити від 8 до 72 символів")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "Пароль має містити хоча б одну літеру і одну цифру")
        String password
) {
}
