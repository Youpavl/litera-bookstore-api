package com.litera.bookstore.mapper;

import com.litera.bookstore.dto.UserResponse;
import com.litera.bookstore.entity.User;
import org.springframework.stereotype.Component;

/** Перетворення User -> DTO (хеш пароля назовні ніколи не віддається). */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole(),
                user.getCreatedAt());
    }
}
