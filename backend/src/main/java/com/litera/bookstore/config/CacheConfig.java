package com.litera.bookstore.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Кешування на двох рівнях:
 * 1) серверний кеш у пам'яті (Caffeine) — окремий термін дії і розмір для кожного кешу;
 * 2) клієнтський HTTP-кеш — заголовок Cache-Control у GET-відповідях (див. контролери).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String CATEGORIES = "categories";
    public static final String CATEGORY_BY_ID = "categoryById";
    public static final String BOOK_BY_ID = "bookById";

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.setAllowNullValues(false);

        // Категорії змінюються рідко — живуть годину
        manager.registerCustomCache(CATEGORIES, Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofHours(1))
                .maximumSize(10)
                .recordStats()
                .build());
        manager.registerCustomCache(CATEGORY_BY_ID, Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofHours(1))
                .maximumSize(100)
                .recordStats()
                .build());

        // Книги (залишок на складі змінюється при замовленнях) — 10 хв, а якщо книгу ніхто не відкриває — 5 хв
        manager.registerCustomCache(BOOK_BY_ID, Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMinutes(10))
                .expireAfterAccess(Duration.ofMinutes(5))
                .maximumSize(1000)
                .recordStats()
                .build());
        return manager;
    }
}
