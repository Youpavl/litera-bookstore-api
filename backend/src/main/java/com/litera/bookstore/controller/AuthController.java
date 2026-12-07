package com.litera.bookstore.controller;

import com.litera.bookstore.dto.AuthResponse;
import com.litera.bookstore.dto.ErrorResponse;
import com.litera.bookstore.dto.LoginRequest;
import com.litera.bookstore.dto.RegisterRequest;
import com.litera.bookstore.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Автентифікація", description = "Реєстрація та вхід, отримання JWT-токена")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Реєстрація покупця", description = "Повертає JWT-токен, щоб одразу можна було працювати")
    @ApiResponse(responseCode = "201", description = "Зареєстровано")
    @ApiResponse(responseCode = "400", description = "Помилка валідації",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Email вже зайнятий",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Вхід", description = "Токен передавати в заголовку Authorization: Bearer <token>")
    @ApiResponse(responseCode = "200", description = "Успішний вхід")
    @ApiResponse(responseCode = "401", description = "Невірний email або пароль",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
