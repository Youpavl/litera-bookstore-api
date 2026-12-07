package com.litera.bookstore.controller;

import com.litera.bookstore.config.OpenApiConfig;
import com.litera.bookstore.dto.BookFilter;
import com.litera.bookstore.dto.BookRequest;
import com.litera.bookstore.dto.BookResponse;
import com.litera.bookstore.dto.ErrorResponse;
import com.litera.bookstore.dto.PageResponse;
import com.litera.bookstore.dto.StockUpdateRequest;
import com.litera.bookstore.service.BookService;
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
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Книги", description = "Каталог книг: пошук, фільтри, сортування, пагінація; керування (ADMIN)")
public class BookController {

    /** Поля, за якими дозволено сортування. */
    private static final Set<String> SORT_FIELDS =
            new LinkedHashSet<>(List.of("id", "title", "price", "discount", "stock", "createdAt"));
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "Каталог книг",
            description = """
                    Усі параметри необов'язкові й комбінуються між собою.
                    Приклад: /api/books?search=гаррі&categoryId=3&minPrice=200&maxPrice=400&inStock=true\
                    &sort=price:asc,title:asc&page=1&size=8""")
    @ApiResponse(responseCode = "200", description = "Сторінка з книгами")
    @ApiResponse(responseCode = "400", description = "Некоректні параметри (ціна, сортування, сторінка)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public PageResponse<BookResponse> search(
            @Parameter(description = "Пошук у назві та описі (без урахування регістру)", example = "поттер")
            @RequestParam(required = false) String search,
            @Parameter(description = "id категорії", example = "3")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Мінімальна ціна (без знижки)", example = "200")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Максимальна ціна (без знижки)", example = "500")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Лише ті, що є на складі", example = "true")
            @RequestParam(required = false) Boolean inStock,
            @Parameter(description = "Лише зі знижкою", example = "false")
            @RequestParam(required = false) Boolean onSale,
            @Parameter(description = "Номер сторінки (з 1)", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Розмір сторінки (1..100)", example = "8")
            @RequestParam(defaultValue = "8") int size,
            @Parameter(description = "Сортування «поле:напрям» через кому. Поля: id, title, price, discount, "
                    + "stock, createdAt. За замовчуванням createdAt:desc", example = "price:asc,title:asc")
            @RequestParam(required = false) List<String> sort) {
        BookFilter filter = new BookFilter(search, categoryId, minPrice, maxPrice, inStock, onSale);
        Pageable pageable = PageRequestFactory.of(page, size, sort, SORT_FIELDS, DEFAULT_SORT);
        return bookService.search(filter, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Книга за id", description = "Кешується на сервері (Caffeine) і в браузері (60 с)")
    @ApiResponse(responseCode = "200", description = "Знайдено")
    @ApiResponse(responseCode = "404", description = "Книгу не знайдено",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<BookResponse> findById(@Parameter(example = "1") @PathVariable Long id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(60, TimeUnit.SECONDS))
                .body(bookService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Додати книгу (ADMIN)", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "201", description = "Книгу додано")
    @ApiResponse(responseCode = "400", description = "Помилка валідації / категорії не існує",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Немає токена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Не адміністратор",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Книга з такою назвою вже існує",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити книгу (ADMIN)", security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
        return bookService.update(id, request);
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Надходження / списання на складі (ADMIN)",
            description = "change > 0 — додати примірники, change < 0 — списати. Залишок не може стати від'ємним",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    public BookResponse changeStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return bookService.changeStock(id, request.change());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити книгу (ADMIN)",
            description = "Книгу, яка вже є в замовленнях, видалити не можна (409)",
            security = @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH))
    @ApiResponse(responseCode = "204", description = "Видалено")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
