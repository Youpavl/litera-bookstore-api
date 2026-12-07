package com.litera.bookstore.dto;

import com.litera.bookstore.entity.Role;

import java.time.LocalDateTime;

public record UserResponse(Long id, String fullName, String email, Role role, LocalDateTime createdAt) {
}
