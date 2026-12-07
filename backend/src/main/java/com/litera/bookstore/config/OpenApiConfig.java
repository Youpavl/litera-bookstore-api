package com.litera.bookstore.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * Кнопка «Authorize» — вставити JWT-токен, отриманий через POST /api/auth/login.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Litera — REST API книжкового онлайн-магазину",
        version = "1.0",
        description = """
                Курсова робота з дисципліни «Розробка клієнт-серверних застосувань».
                Каталог книг і категорій, реєстрація/вхід (JWT), замовлення з перевіркою залишків.
                Адміністратор за замовчуванням: admin@litera.ua / Admin12345.""",
        contact = @Contact(name = "Івашків Павло, КН-421")))
@SecurityScheme(name = OpenApiConfig.BEARER_AUTH, type = SecuritySchemeType.HTTP, scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";
}
