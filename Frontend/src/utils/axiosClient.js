/**
 * Centralised fetch wrapper.
 * All requests go through the API gateway defined in vite.config.js → /api proxy.
 *
 * Usage:
 *   import { http } from '../../../utils/axiosClient';
 *   const data = await http('/shifts?date=2026-01-01');
 *   const result = await http('/shifts', { method: 'POST', body: JSON.stringify(payload) });
 */

const DEFAULT_HEADERS = {
  'Content-Type': 'application/json',
};

export async function http(path, options = {}) {
  const isAbsolute = /^https?:\/\//i.test(path);
  const url = isAbsolute ? path : `/api${path}`;

  // attach auth token automatically if present
  const token = typeof window !== 'undefined' ? localStorage.getItem('auth_token') : null;
  const authHeader = token ? { Authorization: `Bearer ${token}` } : {};

  const headers = { ...DEFAULT_HEADERS, ...authHeader, ...options.headers };

  // ngrok free plan may inject a browser warning page; add header to bypass it when calling API
  try {
    const parsed = new URL(url, typeof window !== 'undefined' ? window.location.origin : 'http://localhost');
    if (parsed.pathname.startsWith('/api')) {
      headers['ngrok-skip-browser-warning'] = '1';
    }
  } catch (e) {
    // ignore
  }

  const res = await fetch(url, {
    cache: 'no-store',
    headers,
    ...options,
  });

  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`);
  return data.result ?? data;
}
