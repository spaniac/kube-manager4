import { test, expect } from '@playwright/test';
import { createApiContext, authHeaders } from './helpers/api.helper';

const ADMIN_EMAIL = 'admin@kubemanager.io';
const ADMIN_PASSWORD = 'admin123!@#';

test.describe('Authentication - UI', () => {
  // These UI tests do their own login, no storageState needed
  test.use({ storageState: { cookies: [], origins: [] } });

  test('should show login page by default', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login/);
    await expect(page.getByRole('heading', { name: /sign in/i })).toBeVisible();
  });

  test('should login with admin credentials', async ({ page }) => {
    await page.goto('/login');

    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByLabel(/password/i).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();

    await expect(page).toHaveURL(/\/(dashboard)?$/);
    await expect(page.getByText(/dashboard/i).first()).toBeVisible();
  });

  test('should show error for invalid credentials', async ({ page }) => {
    await page.goto('/login');

    await page.getByLabel(/email/i).fill('wrong@example.com');
    await page.getByLabel(/password/i).fill('wrongpassword');
    await page.getByRole('button', { name: /sign in/i }).click();

    await expect(page.getByText(/invalid|unauthorized|failed/i)).toBeVisible();
  });

  test('should redirect to login when accessing protected route', async ({ page }) => {
    await page.goto('/clusters');
    await expect(page).toHaveURL(/\/login/);
  });

  test('should logout successfully', async ({ page }) => {
    // Login first
    await page.goto('/login');
    await page.getByLabel(/email/i).fill(ADMIN_EMAIL);
    await page.getByLabel(/password/i).fill(ADMIN_PASSWORD);
    await page.getByRole('button', { name: /sign in/i }).click();
    await expect(page).toHaveURL(/\/(dashboard)?$/);

    // Logout
    await page.getByRole('button', { name: /logout|sign out/i }).click();
    await expect(page).toHaveURL(/\/login/);
  });
});

test.describe('Authentication - API', () => {
  let api: any;
  let token: string;

  test.beforeAll(async () => {
    const ctx = await createApiContext();
    api = ctx.api;
    token = ctx.token;
  });

  test.afterAll(async () => {
    await api?.dispose();
  });

  test('should login via API', async () => {
    const response = await api.post('/api/v1/auth/login', {
      data: { email: ADMIN_EMAIL, password: ADMIN_PASSWORD },
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const accessToken = body.data?.accessToken || body.accessToken;
    expect(accessToken).toBeTruthy();
  });

  test('should refresh token', async () => {
    const response = await api.post('/api/v1/auth/token/refresh', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const newToken = body.data?.accessToken || body.accessToken;
    expect(newToken).toBeTruthy();
  });

  test('should get current user profile', async () => {
    const response = await api.get('/api/v1/users/me', {
      headers: authHeaders(token),
    });
    expect(response.ok()).toBeTruthy();
    const body = await response.json();
    const user = body.data || body;
    expect(user.email).toBe(ADMIN_EMAIL);
  });

  test('should update user profile', async () => {
    const response = await api.put('/api/v1/users/me', {
      headers: authHeaders(token),
      data: { name: 'Admin User' },
    });
    expect(response.ok()).toBeTruthy();
  });

  test('should change password', async () => {
    test.skip(true, 'Skipping to avoid locking out admin during tests');
    const response = await api.put('/api/v1/users/me/password', {
      headers: authHeaders(token),
      data: {
        currentPassword: ADMIN_PASSWORD,
        newPassword: ADMIN_PASSWORD,
      },
    });
    expect(response.ok()).toBeTruthy();
  });
});
