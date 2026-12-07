package com.litera.bookstore.repository;

import com.litera.bookstore.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    /** Для оновлення: чи є ІНША категорія з такою назвою. */
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
