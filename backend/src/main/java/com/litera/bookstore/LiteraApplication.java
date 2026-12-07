package com.litera.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входу RESTful вебсервісу книжкового онлайн-магазину «Litera».
 */
@SpringBootApplication
public class LiteraApplication {

    public static void main(String[] args) {
        SpringApplication.run(LiteraApplication.class, args);
    }
}
