package com.litera.bookstore.service;

import com.litera.bookstore.config.CacheConfig;
import com.litera.bookstore.dto.CategoryRequest;
import com.litera.bookstore.dto.CategoryResponse;
import com.litera.bookstore.entity.Category;
import com.litera.bookstore.exception.BusinessRuleException;
import com.litera.bookstore.exception.DuplicateResourceException;
import com.litera.bookstore.exception.ResourceNotFoundException;
import com.litera.bookstore.mapper.CategoryMapper;
import com.litera.bookstore.repository.BookRepository;
import com.litera.bookstore.repository.CategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryRepository categoryRepository, BookRepository bookRepository,
                           CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.categoryMapper = categoryMapper;
    }

    @Cacheable(CacheConfig.CATEGORIES)
    public List<CategoryResponse> findAll() {
        log.debug("Завантаження категорій з БД (кеш порожній)");
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Cacheable(value = CacheConfig.CATEGORY_BY_ID, key = "#id")
    public CategoryResponse findById(Long id) {
        return categoryMapper.toResponse(getEntity(id));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES, allEntries = true)
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Категорія «%s» вже існує".formatted(name));
        }
        Category saved = categoryRepository.save(categoryMapper.toEntity(request));
        log.info("Створено категорію id={} «{}»", saved.getId(), saved.getName());
        return categoryMapper.toResponse(saved);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.CATEGORIES, allEntries = true),
            @CacheEvict(value = CacheConfig.CATEGORY_BY_ID, key = "#id"),
            // назва категорії є в BookResponse, тож кеш книг теж застарів
            @CacheEvict(value = CacheConfig.BOOK_BY_ID, allEntries = true)
    })
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getEntity(id);
        String name = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Категорія «%s» вже існує".formatted(name));
        }
        categoryMapper.updateEntity(category, request);
        log.info("Оновлено категорію id={}", id);
        return categoryMapper.toResponse(category);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.CATEGORIES, allEntries = true),
            @CacheEvict(value = CacheConfig.CATEGORY_BY_ID, key = "#id")
    })
    public void delete(Long id) {
        Category category = getEntity(id);
        if (bookRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                    "Неможливо видалити категорію «%s»: у ній є книги. Спершу перенесіть або видаліть їх"
                            .formatted(category.getName()));
        }
        categoryRepository.delete(category);
        log.info("Видалено категорію id={}", id);
    }

    private Category getEntity(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Категорію", id));
    }
}
