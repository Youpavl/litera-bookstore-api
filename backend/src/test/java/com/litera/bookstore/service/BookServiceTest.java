package com.litera.bookstore.service;

import com.litera.bookstore.dto.BookFilter;
import com.litera.bookstore.dto.BookRequest;
import com.litera.bookstore.dto.BookResponse;
import com.litera.bookstore.entity.Book;
import com.litera.bookstore.entity.Category;
import com.litera.bookstore.exception.BadRequestException;
import com.litera.bookstore.exception.BusinessRuleException;
import com.litera.bookstore.exception.DuplicateResourceException;
import com.litera.bookstore.mapper.BookMapper;
import com.litera.bookstore.repository.BookRepository;
import com.litera.bookstore.repository.CategoryRepository;
import com.litera.bookstore.repository.OrderItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private OrderItemRepository orderItemRepository;

    private BookService bookService;
    private Category comics;

    @BeforeEach
    void setUp() {
        bookService = new BookService(bookRepository, categoryRepository, orderItemRepository, new BookMapper());
        comics = new Category("Комікси", null);
        comics.setId(4L);
    }

    @Test
    void createSavesBookWithCategory() {
        when(bookRepository.existsByTitleIgnoreCase("Вартові")).thenReturn(false);
        when(categoryRepository.findById(4L)).thenReturn(Optional.of(comics));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book book = invocation.getArgument(0);
            book.setId(50L);
            return book;
        });

        BookResponse response = bookService.create(request("  Вартові  ", 4L));

        assertThat(response.id()).isEqualTo(50L);
        assertThat(response.title()).isEqualTo("Вартові");
        assertThat(response.categoryName()).isEqualTo("Комікси");
        assertThat(response.finalPrice()).isEqualByComparingTo("486.00");
    }

    @Test
    void createRejectsDuplicateTitle() {
        when(bookRepository.existsByTitleIgnoreCase("Вартові")).thenReturn(true);

        assertThatThrownBy(() -> bookService.create(request("Вартові", 4L)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void createRejectsUnknownCategory() {
        when(bookRepository.existsByTitleIgnoreCase("Вартові")).thenReturn(false);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.create(request("Вартові", 99L)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteIsForbiddenWhenBookWasOrdered() {
        Book book = new Book();
        book.setId(5L);
        book.setTitle("Маус");
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));
        when(orderItemRepository.existsByBookId(5L)).thenReturn(true);

        assertThatThrownBy(() -> bookService.delete(5L)).isInstanceOf(BusinessRuleException.class);
        verify(bookRepository, never()).delete(any(Book.class));
    }

    @Test
    void stockCannotBecomeNegative() {
        Book book = new Book();
        book.setId(5L);
        book.setStock(2);
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> bookService.changeStock(5L, -3)).isInstanceOf(BusinessRuleException.class);
        assertThat(book.getStock()).isEqualTo(2);
    }

    @Test
    void searchRejectsInvertedPriceRange() {
        BookFilter filter = new BookFilter(null, null, new BigDecimal("500"), new BigDecimal("100"), null, null);

        assertThatThrownBy(() -> bookService.search(filter, PageRequest.of(0, 8)))
                .isInstanceOf(BadRequestException.class);
    }

    private static BookRequest request(String title, Long categoryId) {
        return new BookRequest(title, "Культовий графічний роман Алана Мура.", new BigDecimal("540.00"), 10, 8,
                "/images/books/watchmen.png", categoryId);
    }
}
