package com.litera.bookstore.mapper;

import com.litera.bookstore.dto.BookRequest;
import com.litera.bookstore.dto.BookResponse;
import com.litera.bookstore.entity.Book;
import com.litera.bookstore.entity.Category;
import org.springframework.stereotype.Component;

/** Перетворення Book <-> DTO. Сутність назовні API не віддається. */
@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
        Category category = book.getCategory();
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getDescription(),
                book.getPrice(),
                book.getDiscount(),
                book.getFinalPrice(),
                book.getStock(),
                book.isInStock(),
                book.getImageUrl(),
                category.getId(),
                category.getName(),
                book.getCreatedAt(),
                book.getUpdatedAt());
    }

    public Book toEntity(BookRequest request, Category category) {
        Book book = new Book();
        updateEntity(book, request, category);
        return book;
    }

    public void updateEntity(Book book, BookRequest request, Category category) {
        book.setTitle(request.title().trim());
        book.setDescription(request.description().trim());
        book.setPrice(request.price());
        book.setDiscount(request.discount());
        book.setStock(request.stock());
        book.setImageUrl(TextUtils.blankToNull(request.imageUrl()));
        book.setCategory(category);
    }
}
