// Картка однієї книги. Ціну зі знижкою (finalPrice) рахує сервер
function BookCard({ book, isAdmin, onEdit, onDelete }) {
  const hasDiscount = book.discount > 0;

  return (
    <div className="card">
      <div className="card-image">
        <img
          src={book.imageUrl || 'https://placehold.co/300x450?text=Без+фото'}
          alt={book.title}
        />
        {hasDiscount && <span className="badge-discount">-{book.discount}%</span>}
        <span className="badge-category">{book.categoryName}</span>
      </div>

      <div className="card-body">
        <h3 className="card-title">{book.title}</h3>
        <p className="card-desc">{book.description}</p>

        <ul className="card-props">
          <li>
            <span className={book.inStock ? 'in-stock' : 'out-stock'}>
              {book.inStock ? `На складі: ${book.stock} шт` : 'Немає в наявності'}
            </span>
          </li>
        </ul>

        <div className="card-price">
          {hasDiscount && <span className="old-price">{book.price} грн</span>}
          <span className="final-price">{book.finalPrice} грн</span>
        </div>

        {isAdmin && (
          <div className="card-actions">
            <button className="btn btn-edit" onClick={() => onEdit(book)}>
              ✎ Редагувати
            </button>
            <button className="btn btn-delete" onClick={() => onDelete(book)}>
              🗑 Видалити
            </button>
          </div>
        )}
      </div>
    </div>
  );
}

export default BookCard;
