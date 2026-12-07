package com.litera.bookstore.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Відповіді 401/403 від Spring Security у тому ж JSON-форматі, що й ErrorResponse.
 */
@Component
public class SecurityErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityErrorHandler.class);

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        log.warn("401 {} {}: потрібна автентифікація", request.getMethod(), request.getRequestURI());
        write(response, HttpStatus.UNAUTHORIZED,
                "Потрібна автентифікація: передайте дійсний JWT-токен у заголовку Authorization", request);
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        log.warn("403 {} {}: недостатньо прав", request.getMethod(), request.getRequestURI());
        write(response, HttpStatus.FORBIDDEN, "Недостатньо прав для виконання цієї дії", request);
    }

    private void write(HttpServletResponse response, HttpStatus status, String message,
                       HttpServletRequest request) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String body = """
                {"timestamp":"%s","status":%d,"error":"%s","message":"%s","path":"%s","fieldErrors":{}}"""
                .formatted(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
                        request.getRequestURI().replace("\"", ""));
        response.getWriter().write(body);
    }
}
