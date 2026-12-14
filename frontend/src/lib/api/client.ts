import axios, { AxiosError, type AxiosInstance } from 'axios';

import type { ApiError } from '@/types';

/**
 * The single axios instance every request goes through.
 *
 * <p>`withCredentials` carries the session: the backend sets an httpOnly cookie that JavaScript
 * cannot read, so there is no token here and nothing in localStorage for an XSS flaw to steal.
 */
const client: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
  withCredentials: true,
});

/**
 * The academic year chosen in the header's year switch, sent on every request. Unset means
 * the current year; the backend refuses a year that is not open yet.
 */
let academicYearId: string | null = null;

export function setAcademicYear(id: string | null) {
  academicYearId = id;
}

client.interceptors.request.use((config) => {
  if (academicYearId) config.headers.set('X-Academic-Year', academicYearId);
  return config;
});

/** Endpoints that own their 401: a failed login is a message on the form, not a redirect. */
const SELF_HANDLED_401 = ['/auth/login', '/auth/logout', '/auth/change-password', '/auth/me'];

let redirecting = false;

/** Sends the browser to the login page once, after the session has actually gone. */
function redirectToLogin() {
  if (typeof window === 'undefined' || redirecting) return;
  if (window.location.pathname.startsWith('/login')) return;
  redirecting = true;
  window.location.replace('/login?reason=expired');
}

client.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiError>) => {
    const url = error.config?.url ?? '';
    if (error.response?.status === 401 && !SELF_HANDLED_401.some((path) => url.includes(path))) {
      redirectToLogin();
    }
    return Promise.reject(error);
  },
);

/** The message to show for a failed request: the backend's own sentence when it has one. */
export function errorMessage(error: unknown, fallback = 'Something went wrong'): string {
  if (axios.isAxiosError<ApiError>(error)) {
    const data = error.response?.data;
    if (data?.validationErrors) {
      const first = Object.values(data.validationErrors)[0];
      if (first) return first;
    }
    if (data?.message) return data.message;
    if (!error.response) return 'Cannot reach the server. Is the backend running?';
  }
  return fallback;
}

export default client;
