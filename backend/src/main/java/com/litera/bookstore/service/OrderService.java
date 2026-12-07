package com.litera.bookstore.service;

import com.litera.bookstore.config.CacheConfig;
import com.litera.bookstore.dto.OrderItemRequest;
import com.litera.bookstore.dto.OrderRequest;
import com.litera.bookstore.dto.OrderResponse;
import com.litera.bookstore.dto.PageResponse;
import com.litera.bookstore.entity.Book;
import com.litera.bookstore.entity.Order;
import com.litera.bookstore.entity.OrderItem;
import com.litera.bookstore.entity.OrderStatus;
import com.litera.bookstore.entity.User;
import com.litera.bookstore.exception.BadRequestException;
import com.litera.bookstore.exception.BusinessRuleException;
import com.litera.bookstore.exception.ForbiddenException;
import com.litera.bookstore.exception.InsufficientStockException;
import com.litera.bookstore.exception.ResourceNotFoundException;
import com.litera.bookstore.mapper.OrderMapper;
import com.litera.bookstore.repository.BookRepository;
import com.litera.bookstore.repository.OrderRepository;
import com.litera.bookstore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Бізнес-логіка замовлень:
 * - перевірка наявності на складі та списання залишків (усе в одній транзакції);
 * - фіксація ціни зі знижкою на момент покупки;
 * - знижка на все замовлення від певної суми (OrderPricingPolicy);
 * - життєвий цикл статусів і повернення книг на склад при скасуванні.
 */
@Service
@Transactional(readOnly = true)
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final OrderPricingPolicy pricingPolicy;
    private final CacheManager cacheManager;
    private final int maxCopiesPerBook;

    public OrderService(OrderRepository orderRepository, BookRepository bookRepository,
                        UserRepository userRepository, OrderMapper orderMapper, OrderPricingPolicy pricingPolicy,
                        CacheManager cacheManager, @Value("${app.order.max-copies-per-book}") int maxCopiesPerBook) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.orderMapper = orderMapper;
        this.pricingPolicy = pricingPolicy;
        this.cacheManager = cacheManager;
        this.maxCopiesPerBook = maxCopiesPerBook;
    }

    @Transactional
    public OrderResponse create(String userEmail, OrderRequest request) {
        User user = userRepository.findByEmailIgnoreCase(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача %s не знайдено".formatted(userEmail)));

        Map<Long, Integer> quantities = mergeQuantities(request.items());

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.NEW);
        order.setShippingAddress(request.shippingAddress().trim());
        order.setPhone(request.phone().trim());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            Long bookId = entry.getKey();
            int quantity = entry.getValue();
            if (quantity > maxCopiesPerBook) {
                throw new BadRequestException("Однієї книги можна замовити не більше %d шт. (книга id=%d)"
                        .formatted(maxCopiesPerBook, bookId));
            }
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> ResourceNotFoundException.of("Книгу", bookId));
            if (book.getStock() < quantity) {
                // виняток відкотить транзакцію — списання попередніх позицій теж скасується
                throw new InsufficientStockException(book.getTitle(), book.getStock(), quantity);
            }
            book.setStock(book.getStock() - quantity);

            OrderItem item = new OrderItem(book, quantity, book.getFinalPrice());
            order.addItem(item);
            subtotal = subtotal.add(item.getLineTotal());
        }

        OrderPricingPolicy.OrderTotals totals = pricingPolicy.calculate(subtotal);
        order.setSubtotal(totals.subtotal());
        order.setDiscountAmount(totals.discount());
        order.setTotalPrice(totals.total());

        Order saved = orderRepository.save(order);
        evictBooksFromCache(quantities.keySet());
        log.info("Створено замовлення id={} користувачем {}: {} позицій, до сплати {} грн (знижка {})",
                saved.getId(), userEmail, saved.getItems().size(), totals.total(), totals.discount());
        return orderMapper.toResponse(saved);
    }

    public PageResponse<OrderResponse> findMyOrders(String userEmail, Pageable pageable) {
        Page<OrderResponse> page = orderRepository.findByUserEmailIgnoreCase(userEmail, pageable)
                .map(orderMapper::toResponse);
        return PageResponse.from(page);
    }

    /** Для адміністратора: усі замовлення, опційно — лише з певним статусом. */
    public PageResponse<OrderResponse> findAll(OrderStatus status, Pageable pageable) {
        Page<Order> page = status == null
                ? orderRepository.findAll(pageable)
                : orderRepository.findByStatus(status, pageable);
        return PageResponse.from(page.map(orderMapper::toResponse));
    }

    /** Покупець бачить лише свої замовлення, адміністратор — будь-які. */
    public OrderResponse findById(Long id, String userEmail, boolean isAdmin) {
        Order order = getEntity(id);
        checkAccess(order, userEmail, isAdmin);
        return orderMapper.toResponse(order);
    }

    /** Скасування замовлення покупцем (або адміністратором). */
    @Transactional
    public OrderResponse cancel(Long id, String userEmail, boolean isAdmin) {
        Order order = getEntity(id);
        checkAccess(order, userEmail, isAdmin);
        if (!order.getStatus().canTransitionTo(OrderStatus.CANCELLED)) {
            throw new BusinessRuleException(
                    "Замовлення в статусі %s скасувати неможливо (лише NEW або CONFIRMED)"
                            .formatted(order.getStatus()));
        }
        restoreStock(order);
        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.flush();
        log.info("Замовлення id={} скасовано користувачем {}", id, userEmail);
        return orderMapper.toResponse(order);
    }

    /** Зміна статусу адміністратором з перевіркою допустимих переходів. */
    @Transactional
    public OrderResponse changeStatus(Long id, OrderStatus newStatus) {
        Order order = getEntity(id);
        OrderStatus current = order.getStatus();
        if (current == newStatus) {
            throw new BusinessRuleException("Замовлення вже має статус " + newStatus);
        }
        if (!current.canTransitionTo(newStatus)) {
            throw new BusinessRuleException("Недопустимий перехід статусу: %s → %s".formatted(current, newStatus));
        }
        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }
        order.setStatus(newStatus);
        orderRepository.flush();
        log.info("Статус замовлення id={} змінено: {} → {}", id, current, newStatus);
        return orderMapper.toResponse(order);
    }

    /** Однакові книги в запиті об'єднуються в одну позицію (порядок зберігається). */
    private Map<Long, Integer> mergeQuantities(List<OrderItemRequest> items) {
        Map<Long, Integer> result = new LinkedHashMap<>();
        for (OrderItemRequest item : items) {
            result.merge(item.bookId(), item.quantity(), Integer::sum);
        }
        return result;
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            Book book = item.getBook();
            book.setStock(book.getStock() + item.getQuantity());
        }
        evictBooksFromCache(order.getItems().stream().map(item -> item.getBook().getId()).toList());
    }

    /** Залишки змінилися — прибираємо ці книги з кешу (програмна інвалідація). */
    private void evictBooksFromCache(Collection<Long> bookIds) {
        Cache cache = cacheManager.getCache(CacheConfig.BOOK_BY_ID);
        if (cache != null) {
            bookIds.forEach(cache::evict);
        }
    }

    private void checkAccess(Order order, String userEmail, boolean isAdmin) {
        if (!isAdmin && !order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new ForbiddenException("Це замовлення належить іншому користувачу");
        }
    }

    private Order getEntity(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Замовлення", id));
    }
}
