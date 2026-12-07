package com.litera.bookstore.config;

import com.litera.bookstore.entity.Role;
import com.litera.bookstore.entity.User;
import com.litera.bookstore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * При старті створює адміністратора, якщо його ще немає.
 * Пароль хешується тим самим PasswordEncoder, що й при реєстрації.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminFullName;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword,
                           @Value("${app.admin.full-name}") String adminFullName) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminFullName = adminFullName;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            log.debug("Адміністратор {} вже існує", adminEmail);
            return;
        }
        User admin = new User(adminFullName, adminEmail.toLowerCase(), passwordEncoder.encode(adminPassword),
                Role.ADMIN);
        userRepository.save(admin);
        log.info("Створено адміністратора {}", adminEmail);
    }
}
