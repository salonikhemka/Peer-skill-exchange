/**
 * api.js — Shared API fetch wrapper for all frontend pages.
 *
 * HOW IT WORKS (for study — this is what interviewers ask about):
 *
 * Every page imports this file. Instead of writing `fetch(...)` directly,
 * all pages call `apiFetch(endpoint, options)`.
 *
 * The key job of apiFetch:
 *   1. Automatically reads the JWT from localStorage
 *   2. Injects it as "Authorization: Bearer <token>" on every request
 *   3. If the server returns 401 (token expired/invalid), clears localStorage
 *      and redirects to login — the user never sees a broken state
 *
 * This is the "interceptor" pattern — one central place handles auth for
 * all network calls, so every page doesn't have to repeat it.
 */

const BASE_URL = 'http://localhost:8080';

async function apiFetch(endpoint, options = {}) {
  const token = localStorage.getItem('token');

  const res = await fetch(`${BASE_URL}${endpoint}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      // Inject JWT if present — this is how every protected endpoint gets auth
      'Authorization': token ? `Bearer ${token}` : '',
      ...options.headers,
    },
  });

  // 401 = token invalid or expired → force re-login
  if (res.status === 401) {
    localStorage.clear();
    window.location.href = 'login.html';
    return;
  }

  // Return parsed JSON (or null for empty responses)
  const text = await res.text();
  try {
    return { ok: res.ok, status: res.status, data: text ? JSON.parse(text) : null };
  } catch {
    return { ok: res.ok, status: res.status, data: text };
  }
}

/** Check if logged in; redirect to login if not */
function requireAuth() {
  const token = localStorage.getItem('token');
  if (!token) {
    window.location.href = 'login.html';
    return false;
  }
  return true;
}

/** Get stored user info */
function getUser() {
  return {
    token:  localStorage.getItem('token'),
    userId: localStorage.getItem('userId'),
    name:   localStorage.getItem('name'),
  };
}

/** Save login response to localStorage */
function saveAuth(data) {
  localStorage.setItem('token',  data.token);
  localStorage.setItem('userId', data.userId);
  localStorage.setItem('name',   data.name);
}

/** Log out */
function logout() {
  localStorage.clear();
  window.location.href = 'login.html';
}
