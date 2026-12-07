package com.litera.bookstore.util;

import com.litera.bookstore.exception.BadRequestException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageRequestFactoryTest {

    private static final Set<String> FIELDS = new LinkedHashSet<>(List.of("id", "title", "price"));
    private static final Sort DEFAULT = Sort.by(Sort.Direction.DESC, "id");

    @Test
    void parsesSeveralSortCriteria() {
        Pageable pageable = PageRequestFactory.of(2, 8, List.of("price:desc", "title"), FIELDS, DEFAULT);

        assertThat(pageable.getPageNumber()).isEqualTo(1); // сторінки API з 1, Spring — з 0
        assertThat(pageable.getPageSize()).isEqualTo(8);
        assertThat(pageable.getSort().getOrderFor("price").getDirection()).isEqualTo(Sort.Direction.DESC);
        assertThat(pageable.getSort().getOrderFor("title").getDirection()).isEqualTo(Sort.Direction.ASC);
        // id додається як стабілізуючий критерій
        assertThat(pageable.getSort().getOrderFor("id")).isNotNull();
    }

    @Test
    void usesDefaultSortWhenParamMissing() {
        Pageable pageable = PageRequestFactory.of(1, 10, null, FIELDS, DEFAULT);

        assertThat(pageable.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void rejectsUnknownSortField() {
        assertThatThrownBy(() -> PageRequestFactory.of(1, 10, List.of("password"), FIELDS, DEFAULT))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("password");
    }

    @Test
    void rejectsWrongDirection() {
        assertThatThrownBy(() -> PageRequestFactory.of(1, 10, List.of("price:up"), FIELDS, DEFAULT))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void rejectsInvalidPageAndSize() {
        assertThatThrownBy(() -> PageRequestFactory.of(0, 10, null, FIELDS, DEFAULT))
                .isInstanceOf(BadRequestException.class);
        assertThatThrownBy(() -> PageRequestFactory.of(1, 500, null, FIELDS, DEFAULT))
                .isInstanceOf(BadRequestException.class);
    }
}
