import { APIRequestContext, request } from '@playwright/test';

const BASE_URL = process.env.BASE_URL || 'http://localhost:3000';
const ADMIN_USERNAME = 'admin';
const ADMIN_PASSWORD = 'admin123!';

export async function login(apiContext: APIRequestContext): Promise<{ accessToken: string; refreshToken: string }> {
  const response = await apiContext.post(`${BASE_URL}/api/v1/auth/login`, {
    data: { username: ADMIN_USERNAME, password: ADMIN_PASSWORD },
  });
  const body = await response.json();
  const accessToken = body.data?.accessToken || body.accessToken;
  const refreshToken = body.data?.refreshToken || body.refreshToken;
  return { accessToken, refreshToken };
}

export async function createApiContext(): Promise<{ api: APIRequestContext; token: string; refreshToken: string }> {
  const api = await request.newContext({ baseURL: BASE_URL });
  const { accessToken, refreshToken } = await login(api);
  return { api, token: accessToken, refreshToken };
}

export function authHeaders(token: string) {
  return { Authorization: `Bearer ${token}` };
}
