-- V1: початкова схема БД книжкового магазину «Litera»
-- 5 взаємопов'язаних таблиць: categories, books, users, orders, order_items

CREATE TABLE categories
(
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

CREATE TABLE books
(
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200)   NOT NULL,
    description VARCHAR(2000)  NOT NULL,
    price       NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    discount    INTEGER        NOT NULL DEFAULT 0 CHECK (discount BETWEEN 0 AND 100),
    stock       INTEGER        NOT NULL DEFAULT 0 CHECK (stock >= 0),
    image_url   VARCHAR(500),
    category_id BIGINT         NOT NULL REFERENCES categories (id),
    version     BIGINT         NOT NULL DEFAULT 0,
    created_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Назва книги унікальна без урахування регістру
CREATE UNIQUE INDEX ux_books_title_lower ON books (LOWER(title));
CREATE INDEX ix_books_category ON books (category_id);
CREATE INDEX ix_books_price ON books (price);

CREATE TABLE users
(
    id            BIGSERIAL PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER')),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX ux_users_email_lower ON users (LOWER(email));

CREATE TABLE orders
(
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT         NOT NULL REFERENCES users (id),
    status           VARCHAR(20)    NOT NULL
        CHECK (status IN ('NEW', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    subtotal         NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0),
    discount_amount  NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0),
    total_price      NUMERIC(12, 2) NOT NULL CHECK (total_price >= 0),
    shipping_address VARCHAR(300)   NOT NULL,
    phone            VARCHAR(20)    NOT NULL,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX ix_orders_user ON orders (user_id);
CREATE INDEX ix_orders_status ON orders (status);

CREATE TABLE order_items
(
    id         BIGSERIAL PRIMARY KEY,
    order_id   BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    book_id    BIGINT         NOT NULL REFERENCES books (id),
    quantity   INTEGER        NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0),
    CONSTRAINT ux_order_items_order_book UNIQUE (order_id, book_id)
);

CREATE INDEX ix_order_items_book ON order_items (book_id);
