# Litera — RESTful вебсервіс книжкового онлайн-магазину

Курсова робота з дисципліни «Розробка клієнт-серверних застосувань».
Виконав: Івашків Павло, група КН-421. Керівник: Слободян Р.О.

Чорнова версія програмної частини: попередній бекенд (Node.js + Express + MongoDB) переписано на
**Java 17 + Spring Boot 4.1 + Spring Data JPA / Hibernate + PostgreSQL**. React-фронтенд адаптовано під новий API.

```
kursova-java/
├── backend/    — Spring Boot REST API (Maven)
├── frontend/   — React + Vite (каталог, фільтри, вхід адміністратора)
└── postman/    — колекція системних тестів (48 запитів з перевірками)
```

## Запуск

### 1. База даних
PostgreSQL (як у ЛР10–11). Створити порожню БД — таблиці й дані створить Flyway:

```sql
CREATE DATABASE litera;
```

Логін/пароль за замовчуванням `postgres` / `postgres`. Інші — через змінні середовища
`DB_USERNAME`, `DB_PASSWORD` (у IntelliJ: Run → Edit Configurations → Environment variables).

### 2. Бекенд
IntelliJ IDEA → Open → `backend/pom.xml` → дочекатися завантаження залежностей Maven →
запустити `LiteraApplication`.

Або з терміналу: `mvn spring-boot:run` (у папці `backend`).

| Що | Адреса |
|---|---|
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

Адміністратор створюється автоматично при першому запуску: **admin@litera.ua / Admin12345**.
Логи: консоль + `backend/logs/litera.log` + `backend/logs/litera-errors.log` (лише WARN/ERROR).

Юніт-тести: `mvn test` (або ПКМ на `src/test/java` → Run All Tests).

### 3. Фронтенд
```bash
cd frontend
npm install
npm run dev
```
Відкрити http://localhost:5173. Обкладинки лежать у `frontend/public/images/books`.
Кнопки «Додати / Редагувати / Видалити» з'являються після входу адміністратора.

### 4. Postman
Import → `postman/Litera.postman_collection.json` → Run collection (по порядку, бекенд має бути запущений).

## Модель даних (5 взаємопов'язаних сутностей)

```mermaid
erDiagram
    CATEGORIES ||--o{ BOOKS : "містить"
    USERS ||--o{ ORDERS : "оформлює"
    ORDERS ||--|{ ORDER_ITEMS : "складається з"
    BOOKS ||--o{ ORDER_ITEMS : "входить у"

    CATEGORIES { bigint id PK
                 varchar name UK
                 varchar description }
    BOOKS { bigint id PK
            varchar title UK
            varchar description
            numeric price
            int discount
            int stock
            varchar image_url
            bigint category_id FK
            bigint version
            timestamp created_at
            timestamp updated_at }
    USERS { bigint id PK
            varchar full_name
            varchar email UK
            varchar password_hash
            varchar role
            timestamp created_at }
    ORDERS { bigint id PK
             bigint user_id FK
             varchar status
             numeric subtotal
             numeric discount_amount
             numeric total_price
             varchar shipping_address
             varchar phone
             timestamp created_at
             timestamp updated_at }
    ORDER_ITEMS { bigint id PK
                  bigint order_id FK
                  bigint book_id FK
                  int quantity
                  numeric unit_price }
```

## Ендпоінти

| Метод | Адреса | Доступ | Опис |
|---|---|---|---|
| POST | `/api/auth/register` | усі | Реєстрація покупця → JWT |
| POST | `/api/auth/login` | усі | Вхід → JWT |
| GET | `/api/users/me` | авторизовані | Мій профіль |
| GET | `/api/categories` | усі | Категорії (кеш) |
| GET | `/api/categories/{id}` | усі | Категорія |
| POST/PUT/DELETE | `/api/categories[/{id}]` | ADMIN | Керування категоріями |
| GET | `/api/books` | усі | Каталог: `search`, `categoryId`, `minPrice`, `maxPrice`, `inStock`, `onSale`, `page`, `size`, `sort=price:asc,title:desc` |
| GET | `/api/books/{id}` | усі | Книга (кеш) |
| POST/PUT/DELETE | `/api/books[/{id}]` | ADMIN | Керування книгами |
| PATCH | `/api/books/{id}/stock` | ADMIN | Надходження/списання `{"change": 5}` |
| POST | `/api/orders` | авторизовані | Оформити замовлення |
| GET | `/api/orders/my` | авторизовані | Мої замовлення |
| GET | `/api/orders/{id}` | власник / ADMIN | Замовлення |
| PATCH | `/api/orders/{id}/cancel` | власник / ADMIN | Скасувати (книги повертаються на склад) |
| GET | `/api/orders?status=NEW` | ADMIN | Усі замовлення |
| PATCH | `/api/orders/{id}/status` | ADMIN | Змінити статус |

## Бізнес-правила
- Під час замовлення перевіряється залишок; книги списуються зі складу в одній транзакції (помилка на будь-якій позиції — відкат усього).
- Ціна позиції фіксується на момент покупки з урахуванням знижки книги.
- Від 1000 грн — додаткова знижка 5% на все замовлення (`app.order.*` у `application.properties`).
- Не більше 10 примірників однієї книги в замовленні; однакові позиції об'єднуються.
- Статуси: `NEW → CONFIRMED → SHIPPED → DELIVERED`, скасування — лише з `NEW`/`CONFIRMED`.
- Книгу, яка вже є в замовленнях, видалити не можна; категорію з книгами — теж.
- Назва книги, назва категорії та email — унікальні без урахування регістру.
- `@Version` на книзі — захист залишку від одночасних змін.

## Відповідність критеріям оцінювання REST API

| № | Критерій | Що зроблено | Макс. |
|---|---|---|---|
| 1 | Сутності | 5 пов'язаних: Category, Book, User, Order, OrderItem | 50 |
| 2 | Валідація | Bean Validation у DTO + унікальність, існування категорії, діапазон цін, ліміти замовлення | 30 |
| 3 | DTO | Усі DTO — `record`, ручні маппери | 30 |
| 4 | Кешування | Caffeine з різним TTL/розміром для кожного кешу + HTTP `Cache-Control` (2 рівні), інвалідація при змінах | 40 |
| 5 | Пагінація | `page`/`size`, відповідь `PageResponse` (номер з 1, totalPages, first/last) | 30 |
| 6 | Фільтрація | 6 параметрів через JPA Specification, комбінуються | 30 |
| 7 | Сортування | Кілька полів `sort=price:asc,title:desc`, білий список полів | 30 |
| 8 | Автентифікація/авторизація | JWT + ролі ADMIN / CUSTOMER (URL-правила + `@PreAuthorize`) | 30 |
| 9 | Swagger | springdoc: описи, параметри, приклади, коди відповідей, кнопка Authorize | 30 |
| 10 | Обробка помилок | `@RestControllerAdvice`, єдиний `ErrorResponse`, помилки по полях | 30 |
| 11 | Логування | Logback: рівні, файли з ротацією, окремий файл WARN+, requestId у кожному рядку | 30 |
| 12 | Тестування | Юніт-тести (JUnit 5 + Mockito) + Postman-колекція сценаріїв | 30 |
| 13 | Бізнес-логіка | Склад, знижки, статуси замовлень, обмеження видалення | 30 |
| 14 | Архітектура | Шари controller/service/repository, DTO+Mapper, Specification, Strategy (OrderPricingPolicy) | 30 |
| 15 | Git | **Зробити:** ініціалізувати репозиторій і комітити регулярно | 15 |
| 16 | Міграції | Flyway: `V1__create_schema.sql`, `V2__seed_categories_and_books.sql` | 15 |
