import axios from 'axios';

// Адреса Java-бекенда (Spring Boot). Можна перевизначити у .env: VITE_API_URL=...
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
});

const TOKEN_KEY = 'litera_token';
const USER_KEY = 'litera_user';

// До кожного запиту додаю JWT-токен, якщо користувач увійшов
api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export const saveSession = ({ token, user }) => {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
};

export const loadUser = () => {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY));
  } catch {
    return null;
  }
};

export const clearSession = () => {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
};

// Текст помилки з відповіді сервера (формат ErrorResponse)
export const errorMessage = (err, fallback) => {
  const data = err.response?.data;
  if (!data) return fallback;
  const fields = Object.values(data.fieldErrors || {});
  return fields.length ? `${data.message}:\n• ${fields.join('\n• ')}` : data.message || fallback;
};

export default api;
