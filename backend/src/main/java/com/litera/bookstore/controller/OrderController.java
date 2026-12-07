package com.litera.bookstore.controller;

import com.litera.bookstore.config.OpenApiConfig;
import com.litera.bookstore.dto.ErrorResponse;
import com.litera.bookstore.dto.OrderRequest;
import com.litera.bookstore.dto.OrderResponse;
import com.litera.bookstore.dto.OrderStatusRequest;
import com.litera.bookstore.dto.PageResponse;
import com.litera.bookstore.entity.OrderStatus;
import com.litera.bookstore.service.OrderService;
import com.litera.bookstore.util.PageRequestFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Замовлення", description = "Оформлення та обробка замовлень")
@SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
public class OrderController {

    private static final Set<String> SORT_FIELDS =
            new LinkedHashSet<>(List.of("id", "createdAt", "totalPrice", "status"));
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Оформити замовлення",
            description = "Перевіряє залишки, списує книги зі складу, фіксує ціни зі знижкою. "
                    + "Від 1000 грн — додаткова знижка 5% на все замовлення")
    @ApiResponse(responseCode = "201", description = "Замовлення створено")
    @ApiResponse(responseCode = "404", description = "Книгу не знайдено",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Недостатньо книг на складі",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request,
                                                Authentication authentication) {
        OrderResponse created = orderService.create(authentication.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/my")
    @Operation(summary = "Мої замовлення")
    public PageResponse<OrderResponse> findMy(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @Parameter(example = "createdAt:desc") @RequestParam(required = false) List<String> sort,
            Authentication authentication) {
        Pageable pageable = PageRequestFactory.of(page, size, sort, SORT_FIELDS, DEFAULT_SORT);
        return orderService.findMyOrders(authentication.getName(), pageable);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Усі замовлення (ADMIN)", description = "Можна відфільтрувати за статусом")
    public PageResponse<OrderResponse> findAll(
            @Parameter(description = "Статус замовлення", example = "NEW")
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @Parameter(example = "totalPrice:desc") @RequestParam(required = false) List<String> sort) {
        Pageable pageable = PageRequestFactory.of(page, size, sort, SORT_FIELDS, DEFAULT_SORT);
        return orderService.findAll(status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Замовлення за id", description = "Покупець бачить лише свої замовлення")
    @ApiResponse(responseCode = "403", description = "Чуже замовлення",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public OrderResponse findById(@PathVariable Long id, Authentication authentication) {
        return orderService.findById(id, authentication.getName(), isAdmin(authentication));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Скасувати замовлення",
            description = "Можна лише в статусі NEW або CONFIRMED; книги повертаються на склад")
    @ApiResponse(responseCode = "409", description = "Замовлення вже відправлене/доставлене",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public OrderResponse cancel(@PathVariable Long id, Authentication authentication) {
        return orderService.cancel(id, authentication.getName(), isAdmin(authentication));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Змінити статус (ADMIN)",
            description = "Дозволені переходи: NEW→CONFIRMED/CANCELLED, CONFIRMED→SHIPPED/CANCELLED, SHIPPED→DELIVERED")
    @ApiResponse(responseCode = "409", description = "Недопустимий перехід статусу",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return orderService.changeStatus(id, request.status());
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
