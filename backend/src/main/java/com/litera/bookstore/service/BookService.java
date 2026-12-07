package com.litera.bookstore.service;

import com.litera.bookstore.config.CacheConfig;
import com.litera.bookstore.dto.BookFilter;
import com.litera.bookstore.dto.BookRequest;
import com.litera.bookstore.dto.BookResponse;
import com.litera.bookstore.dto.PageResponse;
import com.litera.bookstore.entity.Book;
import com.litera.bookstore.entity.Category;
import com.litera.bookstore.exception.BadRequestException;
import com.litera.bookstore.exception.BusinessRuleException;
import com.litera.bookstore.exception.DuplicateResourceException;
import com.litera.bookstore.exception.ResourceNotFoundException;
import com.litera.bookstore.mapper.BookMapper;
import com.litera.bookstore.repository.BookRepository;
import com.litera.bookstore.repository.CategoryRepository;
import com.litera.bookstore.repository.OrderItemRepository;
import com.litera.bookstore.specification.BookSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;
    private final BookMapper bookMapper;

    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository,
                       OrderItemRepository orderItemRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
        this.bookMapper = bookMapper;
    }

    /** Каталог: фільтрація за кількома параметрами + сортування + пагінація. */
    public PageResponse<BookResponse> search(BookFilter filter, Pageable pageable) {
        if (filter.minPrice() != null && filter.maxPrice() != null
                && filter.minPrice().compareTo(filter.maxPrice()) > 0) {
            throw new BadRequestException("Мінімальна ціна не може бути більшою за максимальну");
        }
        Specification<Book> spec = BookSpecifications.fromFilter(filter);
        Page<BookResponse> page = bookRepository.findAll(spec, pageable).map(bookMapper::toResponse);
        log.debug("Пошук книг {}: знайдено {}", filter, page.getTotalElements());
        return PageResponse.from(page);
    }

    @Cacheable(value = CacheConfig.BOOK_BY_ID, key = "#id")
    public BookResponse findById(Long id) {
        log.debug("Книга id={} завантажується з БД (немає в кеші)", id);
        return bookMapper.toResponse(getEntity(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        String title = request.title().trim();
        if (bookRepository.existsByTitleIgnoreCase(title)) {
            throw new DuplicateResourceException("Книга з назвою «%s» вже існує".formatted(title));
        }
        Book book = bookMapper.toEntity(request, getCategory(request.categoryId()));
        Book saved = bookRepository.save(book);
        log.info("Додано книгу id={} «{}»", saved.getId(), saved.getTitle());
        return bookMapper.toResponse(saved);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.BOOK_BY_ID, key = "#id")
    public BookResponse update(Long id, BookRequest request) {
        Book book = getEntity(id);
        String title = request.title().trim();
        if (bookRepository.existsByTitleIgnoreCaseAndIdNot(title, id)) {
            throw new DuplicateResourceException("Книга з назвою «%s» вже існує".formatted(title));
        }
        bookMapper.updateEntity(book, request, getCategory(request.categoryId()));
        // flush — щоб @PreUpdate/@Version спрацювали до формування відповіді
        bookRepository.flush();
        log.info("Оновлено книгу id={}", id);
        return bookMapper.toResponse(book);
    }

    /** Надходження (change > 0) або списання (change < 0) книг на складі. */
    @Transactional
    @CacheEvict(value = CacheConfig.BOOK_BY_ID, key = "#id")
    public BookResponse changeStock(Long id, int change) {
        if (change == 0) {
            throw new BadRequestException("Зміна залишку не може дорівнювати 0");
        }
        Book book = getEntity(id);
        int newStock = book.getStock() + change;
        if (newStock < 0) {
            throw new BusinessRuleException("Неможливо списати %d шт.: на складі лише %d"
                    .formatted(-change, book.getStock()));
        }
        book.setStock(newStock);
        bookRepository.flush();
        log.info("Залишок книги id={} змінено на {} (тепер {})", id, change, newStock);
        return bookMapper.toResponse(book);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.BOOK_BY_ID, key = "#id")
    public void delete(Long id) {
        Book book = getEntity(id);
        if (orderItemRepository.existsByBookId(id)) {
            throw new BusinessRuleException(
                    "Книгу «%s» вже замовляли, тому її не можна видалити (історія замовлень). Встановіть залишок 0"
                            .formatted(book.getTitle()));
        }
        bookRepository.delete(book);
        log.info("Видалено книгу id={} «{}»", id, book.getTitle());
    }

    private Book getEntity(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Книгу", id));
    }

    private Category getCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BadRequestException("Категорії з id=%d не існує".formatted(categoryId)));
    }
}
