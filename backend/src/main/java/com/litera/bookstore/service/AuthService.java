package com.litera.bookstore.service;

import com.litera.bookstore.dto.AuthResponse;
import com.litera.bookstore.dto.LoginRequest;
import com.litera.bookstore.dto.RegisterRequest;
import com.litera.bookstore.dto.UserResponse;
import com.litera.bookstore.entity.Role;
import com.litera.bookstore.entity.User;
import com.litera.bookstore.exception.DuplicateResourceException;
import com.litera.bookstore.exception.ResourceNotFoundException;
import com.litera.bookstore.exception.UnauthorizedException;
import com.litera.bookstore.mapper.UserMapper;
import com.litera.bookstore.repository.UserRepository;
import com.litera.bookstore.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    /** Реєстрація покупця. Роль ADMIN через API отримати неможливо. */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Користувач з email %s вже зареєстрований".formatted(email));
        }
        User user = new User(request.fullName().trim(), email, passwordEncoder.encode(request.password()),
                Role.CUSTOMER);
        User saved = userRepository.save(user);
        log.info("Зареєстровано користувача id={} {}", saved.getId(), email);
        return buildResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> {
                    log.warn("Невдала спроба входу: {}", request.email());
                    return new UnauthorizedException("Невірний email або пароль");
                });
        log.info("Вхід користувача {} ({})", user.getEmail(), user.getRole());
        return buildResponse(user);
    }

    public UserResponse getProfile(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача %s не знайдено".formatted(email)));
    }

    private AuthResponse buildResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), TOKEN_TYPE, jwtService.getExpirationSeconds(),
                userMapper.toResponse(user));
    }
}
