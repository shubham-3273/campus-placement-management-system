import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';
const TOKEN_KEY = 'cpms_jwt_token';

/**
 * Token storage note: Because the backend uses stateless Authorization: Bearer JWT
 * headers, we store the token in sessionStorage (cleared when the tab closes, reducing
 * persistence exposure compared to localStorage) and pair it with React's built-in XSS escaping.
 * For production deployments over HTTPS, HttpOnly SameSite cookies can be enabled server-side.
 */
export const tokenStorage = {
  get: () => sessionStorage.getItem(TOKEN_KEY),
  set: (token: string) => sessionStorage.setItem(TOKEN_KEY, token),
  clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = tokenStorage.get();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401 && !err.config?.url?.includes('/api/auth/login')) {
      tokenStorage.clear();
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(err);
  }
);

export function extractErrorMessage(err: unknown): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as { message?: string; validationErrors?: Record<string, string> } | undefined;
    if (data?.validationErrors && Object.keys(data.validationErrors).length > 0) {
      return Object.entries(data.validationErrors).map(([k, v]) => `${k}: ${v}`).join(' | ');
    }
    return data?.message || err.message || 'Request failed';
  }
  return 'An unexpected error occurred';
}
