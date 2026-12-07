package com.litera.bookstore.mapper;

import com.litera.bookstore.dto.CategoryRequest;
import com.litera.bookstore.dto.CategoryResponse;
import com.litera.bookstore.entity.Category;
import org.springframework.stereotype.Component;

/** Перетворення Category <-> DTO. */
@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }

    public Category toEntity(CategoryRequest request) {
        Category category = new Category();
        updateEntity(category, request);
        return category;
    }

    public void updateEntity(Category category, CategoryRequest request) {
        category.setName(request.name().trim());
        category.setDescription(TextUtils.blankToNull(request.description()));
    }
}
