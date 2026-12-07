package com.litera.bookstore.controller;

import com.litera.bookstore.config.OpenApiConfig;
import com.litera.bookstore.dto.UserResponse;
import com.litera.bookstore.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Користувачі")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    @Operation(summary = "Профіль поточного користувача",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    public UserResponse me(Authentication authentication) {
        return authService.getProfile(authentication.getName());
    }
}
