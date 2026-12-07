import { useState } from 'react';
import api, { errorMessage, saveSession } from '../api';

// Вхід у систему: отримую JWT-токен і зберігаю його в localStorage
function LoginModal({ isOpen, onClose, onLogin }) {
  const [email, setEmail] = useState('admin@litera.ua');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  if (!isOpen) return null;

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    try {
      const { data } = await api.post('/auth/login', { email, password });
      saveSession(data);
      onLogin(data.user);
    } catch (err) {
      setError(errorMessage(err, 'Не вдалося увійти. Перевірте, чи запущено сервер.'));
    }
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal modal-small" onClick={(e) => e.stopPropagation()}>
        <h2 className="modal-title">Вхід</h2>
        <form onSubmit={handleSubmit} noValidate>
          <div className="form-group">
            <label>Email</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
          <div className="form-group">
            <label>Пароль</label>
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
          </div>
          {error && <span className="error" style={{ whiteSpace: 'pre-line' }}>{error}</span>}
          <div className="modal-actions">
            <button type="submit" className="btn btn-primary">Увійти</button>
            <button type="button" className="btn btn-secondary" onClick={onClose}>Скасувати</button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default LoginModal;
