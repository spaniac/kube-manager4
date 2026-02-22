import ky from 'ky';
import type { ErrorResponse, ValidationError } from './types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

export class ApiError extends Error {
  readonly status: number;
  readonly code: string;
  readonly detail: string | null;
  readonly traceId: string;
  readonly validationErrors: ValidationError[] | null;

  constructor(errorResponse: ErrorResponse, status: number) {
    super(errorResponse.message);
    this.name = 'ApiError';
    this.status = status;
    this.code = errorResponse.code;
    this.detail = errorResponse.detail;
    this.traceId = errorResponse.traceId;
    this.validationErrors = errorResponse.validationErrors;
  }
}

let isRefreshing = false;
let refreshPromise: Promise<boolean> | null = null;

async function tryRefreshToken(): Promise<boolean> {
  if (isRefreshing && refreshPromise) {
    return refreshPromise;
  }

  isRefreshing = true;
  refreshPromise = (async () => {
    try {
      const refreshToken = localStorage.getItem('km-refresh-token');
      if (!refreshToken) return false;

      const response = await ky
        .post(`${API_BASE_URL}/api/v1/auth/token/refresh`, {
          json: { refreshToken },
        })
        .json<{ data: { accessToken: string; refreshToken: string } }>();

      localStorage.setItem('km-access-token', response.data.accessToken);
      localStorage.setItem('km-refresh-token', response.data.refreshToken);
      return true;
    } catch {
      localStorage.removeItem('km-access-token');
      localStorage.removeItem('km-refresh-token');
      return false;
    } finally {
      isRefreshing = false;
      refreshPromise = null;
    }
  })();

  return refreshPromise;
}

export const apiClient = ky.create({
  prefixUrl: `${API_BASE_URL}/api/v1`,
  timeout: 30_000,
  retry: 0,
  hooks: {
    beforeRequest: [
      (request) => {
        const token = localStorage.getItem('km-access-token');
        if (token) {
          request.headers.set('Authorization', `Bearer ${token}`);
        }
      },
    ],
    afterResponse: [
      async (request, _options, response) => {
        if (response.status === 401 && !request.url.includes('/auth/')) {
          const refreshed = await tryRefreshToken();
          if (refreshed) {
            const token = localStorage.getItem('km-access-token');
            if (token) {
              request.headers.set('Authorization', `Bearer ${token}`);
            }
            return ky(request);
          }
          window.location.href = '/login';
        }
      },
    ],
    beforeError: [
      async (error) => {
        const { response } = error;
        if (response) {
          try {
            const body = (await response.json()) as { data: ErrorResponse };
            throw new ApiError(body.data, response.status);
          } catch (e) {
            if (e instanceof ApiError) throw e;
          }
        }
        return error;
      },
    ],
  },
});
