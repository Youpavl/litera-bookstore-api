package com.litera.bookstore.service;

import com.litera.bookstore.dto.OrderItemRequest;
import com.litera.bookstore.dto.OrderRequest;
import com.litera.bookstore.dto.OrderResponse;
import com.litera.bookstore.entity.Book;
import com.litera.bookstore.entity.Category;
import com.litera.bookstore.entity.Order;
import com.litera.bookstore.entity.OrderItem;
import com.litera.bookstore.entity.OrderStatus;
import com.litera.bookstore.entity.Role;
import com.litera.bookstore.entity.User;
import com.litera.bookstore.exception.BadRequestException;
import com.litera.bookstore.exception.BusinessRuleException;
import com.litera.bookstore.exception.ForbiddenException;
import com.litera.bookstore.exception.InsufficientStockException;
import com.litera.bookstore.mapper.OrderMapper;
import com.litera.bookstore.repository.BookRepository;
import com.litera.bookstore.repository.OrderRepository;
import com.litera.bookstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final String EMAIL = "buyer@example.com";

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CacheManager cacheManager;

    private OrderService orderService;
    private User buyer;

    @BeforeEach
    void setUp() {
        OrderPricingPolicy pricing = new OrderPricingPolicy(new BigDecimal("1000"), 5);
        orderService = new OrderService(orderRepository, bookRepository, userRepository, new OrderMapper(),
                pricing, cacheManager, 10);
        buyer = new User("Покупець", EMAIL, "hash", Role.CUSTOMER);
        buyer.setId(7L);
    }

    @Test
    void createDecrementsStockAndCalculatesTotalsWithBulkDiscount() {
        Book dune = book(1L, "Дюна", "300.00", 10, 5);     // 270 грн за шт.
        Book got = book(2L, "Гра престолів", "500.00", 0, 3);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(buyer));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(dune));
        when(bookRepository.findById(2L)).thenReturn(Optional.of(got));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.create(EMAIL, request(
                new OrderItemRequest(1L, 2), new OrderItemRequest(2L, 1)));

        // 2 * 270 + 500 = 1040 >= 1000 -> знижка 5% = 52
        assertThat(response.subtotal()).isEqualByComparingTo("1040.00");
        assertThat(response.discountAmount()).isEqualByComparingTo("52.00");
        assertThat(response.totalPrice()).isEqualByComparingTo("988.00");
        assertThat(response.status()).isEqualTo(OrderStatus.NEW);
        assertThat(response.items()).hasSize(2);
        assertThat(dune.getStock()).isEqualTo(3);
        assertThat(got.getStock()).isEqualTo(2);
    }

    @Test
    void createMergesDuplicateBooksIntoOnePosition() {
        Book dune = book(1L, "Дюна", "100.00", 0, 10);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(buyer));
        when(bookRepository.findById(1L)).thenReturn(Optional.of(dune));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.create(EMAIL, request(
                new OrderItemRequest(1L, 1), new OrderItemRequest(1L, 2)));

        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).quantity()).isEqualTo(3);
        assertThat(response.discountAmount()).isEqualByComparingTo("0");
        assertThat(dune.getStock()).isEqualTo(7);
    }

    @Test
    void createFailsWhenNotEnoughStock() {
        Book maus = book(3L, "Маус", "420.00", 5, 1);
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(buyer));
        when(bookRepository.findById(3L)).thenReturn(Optional.of(maus));

        assertThatThrownBy(() -> orderService.create(EMAIL, request(new OrderItemRequest(3L, 2))))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Маус");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createFailsWhenTooManyCopiesOfOneBook() {
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(buyer));

        assertThatThrownBy(() -> orderService.create(EMAIL, request(
                new OrderItemRequest(1L, 6), new OrderItemRequest(1L, 5))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void cancelReturnsBooksToStock() {
        Book dune = book(1L, "Дюна", "300.00", 0, 3);
        Order order = order(OrderStatus.NEW, buyer, dune, 2);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.cancel(100L, EMAIL, false);

        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(dune.getStock()).isEqualTo(5);
    }

    @Test
    void cancelShippedOrderIsForbiddenByBusinessRules() {
        Order order = order(OrderStatus.SHIPPED, buyer, book(1L, "Дюна", "300.00", 0, 3), 1);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(100L, EMAIL, false))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void customerCannotCancelSomeoneElsesOrder() {
        Order order = order(OrderStatus.NEW, buyer, book(1L, "Дюна", "300.00", 0, 3), 1);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancel(100L, "other@example.com", false))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void adminCannotSkipStatuses() {
        Order order = order(OrderStatus.NEW, buyer, book(1L, "Дюна", "300.00", 0, 3), 1);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.changeStatus(100L, OrderStatus.DELIVERED))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("NEW");
    }

    @Test
    void adminConfirmsNewOrder() {
        Order order = order(OrderStatus.NEW, buyer, book(1L, "Дюна", "300.00", 0, 3), 1);
        when(orderRepository.findById(100L)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.changeStatus(100L, OrderStatus.CONFIRMED);

        assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
    }

    private static OrderRequest request(OrderItemRequest... items) {
        return new OrderRequest(List.of(items), "м. Тернопіль, вул. Руська, 1", "+380671234567");
    }

    private static Book book(Long id, String title, String price, int discount, int stock) {
        Category category = new Category("Художня література", null);
        category.setId(1L);
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setPrice(new BigDecimal(price));
        book.setDiscount(discount);
        book.setStock(stock);
        book.setCategory(category);
        return book;
    }

    private static Order order(OrderStatus status, User user, Book book, int quantity) {
        Order order = new Order();
        order.setId(100L);
        order.setUser(user);
        order.setStatus(status);
        order.addItem(new OrderItem(book, quantity, book.getFinalPrice()));
        return order;
    }
}
