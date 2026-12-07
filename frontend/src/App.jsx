import { useState, useEffect, useCallback } from 'react';
import api, { clearSession, errorMessage, loadUser } from './api';
import BookCard from './components/BookCard';
import BookFormModal from './components/BookFormModal';
import ConfirmModal from './components/ConfirmModal';
import LoginModal from './components/LoginModal';

// Значення — це параметр sort для Java-API у форматі «поле:напрям»
const SORT_OPTIONS = [
  { value: 'createdAt:desc', label: 'Спочатку нові' },
  { value: 'price:asc', label: 'Ціна: від дешевших' },
  { value: 'price:desc', label: 'Ціна: від дорожчих' },
  { value: 'title:asc', label: 'Назва: А–Я' },
  { value: 'title:desc', label: 'Назва: Я–А' },
  { value: 'discount:desc,price:asc', label: 'Найбільша знижка' },
];

const PAGE_SIZE = 8;

function App() {
  const [books, setBooks] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Поточний користувач (з JWT-сесії) — адмін бачить кнопки керування
  const [user, setUser] = useState(loadUser);
  const isAdmin = user?.role === 'ADMIN';

  // Фільтри, сортування і сторінка
  const [search, setSearch] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [inStock, setInStock] = useState(false);
  const [onSale, setOnSale] = useState(false);
  const [sort, setSort] = useState(SORT_OPTIONS[0].value);
  const [page, setPage] = useState(1);
  const [pages, setPages] = useState(1);
  const [total, setTotal] = useState(0);

  // Модальні вікна
  const [showForm, setShowForm] = useState(false);
  const [showLogin, setShowLogin] = useState(false);
  const [editingBook, setEditingBook] = useState(null);
  const [deletingBook, setDeletingBook] = useState(null);

  // Категорії вантажу один раз (сервер їх кешує)
  useEffect(() => {
    api.get('/categories')
      .then(({ data }) => setCategories(data))
      .catch(() => setCategories([]));
  }, []);

  const fetchBooks = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      // Порожні фільтри не відправляю — сервер їх просто не застосує
      const params = { page, size: PAGE_SIZE, sort };
      if (search.trim()) params.search = search.trim();
      if (categoryId) params.categoryId = categoryId;
      if (minPrice !== '') params.minPrice = minPrice;
      if (maxPrice !== '') params.maxPrice = maxPrice;
      if (inStock) params.inStock = true;
      if (onSale) params.onSale = true;

      const { data } = await api.get('/books', { params });
      setBooks(data.content);
      setPages(Math.max(data.totalPages, 1));
      setTotal(data.totalElements);
    } catch (err) {
      setBooks([]);
      setError(errorMessage(err, 'Не вдалося завантажити книги. Перевірте, чи запущено сервер.'));
    } finally {
      setLoading(false);
    }
  }, [search, categoryId, minPrice, maxPrice, inStock, onSale, sort, page]);

  useEffect(() => {
    fetchBooks();
  }, [fetchBooks]);

  // Змінився будь-який фільтр — повертаюсь на 1-шу сторінку
  useEffect(() => {
    setPage(1);
  }, [search, categoryId, minPrice, maxPrice, inStock, onSale, sort]);

  const handleSave = async (bookData) => {
    try {
      if (editingBook) {
        await api.put(`/books/${editingBook.id}`, bookData);
      } else {
        await api.post('/books', bookData);
      }
      setShowForm(false);
      setEditingBook(null);
      fetchBooks();
    } catch (err) {
      alert(errorMessage(err, 'Помилка збереження'));
    }
  };

  const handleDelete = async () => {
    try {
      await api.delete(`/books/${deletingBook.id}`);
      setDeletingBook(null);
      if (books.length === 1 && page > 1) setPage(page - 1);
      else fetchBooks();
    } catch (err) {
      setDeletingBook(null);
      alert(errorMessage(err, 'Помилка видалення'));
    }
  };

  const handleLogout = () => {
    clearSession();
    setUser(null);
  };

  return (
    <div className="app">
      <header className="header">
        <div className="container header-inner">
          <h1 className="logo">📚 Litera</h1>
          <div className="header-actions">
            {isAdmin && (
              <button
                className="btn btn-primary"
                onClick={() => {
                  setEditingBook(null);
                  setShowForm(true);
                }}
              >
                + Додати книгу
              </button>
            )}
            {user ? (
              <>
                <span className="user-badge">{user.fullName} ({user.role === 'ADMIN' ? 'адмін' : 'покупець'})</span>
                <button className="btn btn-secondary" onClick={handleLogout}>Вийти</button>
              </>
            ) : (
              <button className="btn btn-secondary" onClick={() => setShowLogin(true)}>Увійти</button>
            )}
          </div>
        </div>
      </header>

      <main className="container">
        <div className="toolbar">
          <input
            className="toolbar-search"
            type="text"
            placeholder="Пошук за назвою або описом..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />

          <select value={categoryId} onChange={(e) => setCategoryId(e.target.value)}>
            <option value="">Усі категорії</option>
            {categories.map((c) => (
              <option key={c.id} value={c.id}>{c.name}</option>
            ))}
          </select>

          <select value={sort} onChange={(e) => setSort(e.target.value)}>
            {SORT_OPTIONS.map((o) => (
              <option key={o.value} value={o.value}>{o.label}</option>
            ))}
          </select>
        </div>

        <div className="toolbar toolbar-filters">
          <input
            type="number"
            min="0"
            placeholder="Ціна від"
            value={minPrice}
            onChange={(e) => setMinPrice(e.target.value)}
          />
          <input
            type="number"
            min="0"
            placeholder="Ціна до"
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)}
          />
          <label className="checkbox">
            <input type="checkbox" checked={inStock} onChange={(e) => setInStock(e.target.checked)} />
            Є на складі
          </label>
          <label className="checkbox">
            <input type="checkbox" checked={onSale} onChange={(e) => setOnSale(e.target.checked)} />
            Зі знижкою
          </label>
        </div>

        {loading && <p className="info">Завантаження...</p>}
        {error && <p className="info error" style={{ whiteSpace: 'pre-line' }}>{error}</p>}

        {!loading && !error && books.length === 0 && <p className="info">Книг не знайдено.</p>}

        {!loading && !error && books.length > 0 && (
          <>
            <p className="result-count">Знайдено книг: {total}</p>

            <div className="grid">
              {books.map((book) => (
                <BookCard
                  key={book.id}
                  book={book}
                  isAdmin={isAdmin}
                  onEdit={(b) => {
                    setEditingBook(b);
                    setShowForm(true);
                  }}
                  onDelete={setDeletingBook}
                />
              ))}
            </div>

            {pages > 1 && (
              <div className="pagination">
                <button className="btn btn-secondary" disabled={page === 1} onClick={() => setPage(page - 1)}>
                  ← Назад
                </button>
                <span className="page-info">
                  Сторінка {page} з {pages}
                </span>
                <button className="btn btn-secondary" disabled={page === pages} onClick={() => setPage(page + 1)}>
                  Далі →
                </button>
              </div>
            )}
          </>
        )}
      </main>

      <BookFormModal
        isOpen={showForm}
        editingBook={editingBook}
        categories={categories}
        onSubmit={handleSave}
        onCancel={() => {
          setShowForm(false);
          setEditingBook(null);
        }}
      />

      <ConfirmModal
        isOpen={deletingBook !== null}
        title="Видалити книгу?"
        message={`Книга «${deletingBook?.title}» буде видалена назавжди.`}
        onConfirm={handleDelete}
        onCancel={() => setDeletingBook(null)}
      />

      <LoginModal
        isOpen={showLogin}
        onClose={() => setShowLogin(false)}
        onLogin={(loggedUser) => {
          setUser(loggedUser);
          setShowLogin(false);
        }}
      />
    </div>
  );
}

export default App;
