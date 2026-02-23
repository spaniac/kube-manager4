import { APIRequestContext, request } from '@playwright/test';

const BASE_URL = process.env.BASE_URL || 'http://localhost:3000';
const ADMIN_EMAIL = 'admin@kubemanager.io';
const ADMIN_PASSWORD = 'admin123!@#';

export async function login(apiContext: APIRequestContext): Promise<string> {
  const response = await apiContext.post(`${BASE_URL}/api/v1/auth/login`, {
    data: { email: ADMIN_EMAIL, password: ADMIN_PASSWORD },
  });
  const body = await response.json();
  return body.data?.accessToken || body.accessToken;
}

export async function createApiContext(): Promise<{ api: APIRequestContext; token: string }> {
  const api = await request.newContext({ baseURL: BASE_URL });
  const token = await login(api);
  return { api, token };
}

export function authHeaders(token: string) {
  return { Authorization: `Bearer ${token}` };
}
